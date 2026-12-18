package io.github.warleysr.dechainer.data

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.provider.Telephony
import android.telecom.TelecomManager
import androidx.core.content.edit
import io.github.warleysr.dechainer.models.SuspensionReason
import java.text.DateFormat
import java.util.Date

/** Apps that no rule may suspend or hide: phone, messages, maps, banking and so on. */
object EssentialApps {
    private const val PREFS = "essential_apps"
    private const val KEY = "packages"

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun get(context: Context): Set<String> = prefs(context).getStringSet(KEY, emptySet()) ?: emptySet()

    fun contains(context: Context, pkg: String) = pkg in get(context)

    /** Marking an app also releases it, whatever rule held it. */
    fun set(context: Context, pkg: String, essential: Boolean) {
        val current = get(context)
        prefs(context).edit { putStringSet(KEY, if (essential) current + pkg else current - pkg) }
        if (!essential) return
        val dpm = DeviceAdmin.policyManager
        if (!dpm.isAdminActive(DeviceAdmin.component)) return
        runCatching { dpm.setPackagesSuspended(DeviceAdmin.component, arrayOf(pkg), false) }
        AllowlistMode.sync(context)
        AppRepository.invalidateCache()
    }
}

/** Allowlist mode: every app with a launcher icon is hidden unless it is approved. */
object AllowlistMode {
    private const val PREFS = "allowlist_mode"
    private const val KEY_ENABLED = "enabled"
    private const val KEY_APPROVED = "approved"
    private const val KEY_HIDDEN = "hidden_by_mode"

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun isEnabled(context: Context) = prefs(context).getBoolean(KEY_ENABLED, false)

    fun approved(context: Context): Set<String> =
        prefs(context).getStringSet(KEY_APPROVED, emptySet()) ?: emptySet()

    fun setEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit { putBoolean(KEY_ENABLED, enabled) }
        sync(context)
    }

    fun setApproved(context: Context, pkg: String, approved: Boolean) {
        val current = approved(context)
        prefs(context).edit { putStringSet(KEY_APPROVED, if (approved) current + pkg else current - pkg) }
        sync(context)
    }

    /** Apps the phone needs to stay usable and recoverable; the mode never hides them. */
    private fun exempt(context: Context): Set<String> {
        val pm = context.packageManager
        val home = pm.resolveActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), 0)
            ?.activityInfo?.packageName
        val dialer = (context.getSystemService(Context.TELECOM_SERVICE) as TelecomManager).defaultDialerPackage
        val sms = Telephony.Sms.getDefaultSmsPackage(context)
        val keyboard = Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
            ?.substringBefore('/')
        return setOfNotNull(
            context.packageName, home, dialer, sms, keyboard,
            "com.android.settings", "com.android.vending", "moe.shizuku.privileged.api"
        )
    }

    private fun kept(context: Context) = approved(context) + exempt(context) + EssentialApps.get(context)

    private fun launchable(context: Context): Set<String> = context.packageManager
        .queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
        .map { it.activityInfo.packageName }.toSet()

    /** What turning the mode on would hide right now, for the confirmation dialog. */
    fun wouldHide(context: Context): Set<String> = launchable(context) - kept(context)

    fun sync(context: Context) {
        val dpm = DeviceAdmin.policyManager
        val admin = DeviceAdmin.component
        if (!dpm.isAdminActive(admin)) return

        val hidden = prefs(context).getStringSet(KEY_HIDDEN, emptySet()) ?: emptySet()
        val enabled = isEnabled(context)
        val kept = kept(context)

        val toShow = if (enabled) hidden.filter { it in kept } else hidden
        toShow.forEach { runCatching { dpm.setApplicationHidden(admin, it, false) } }

        val newlyHidden = if (!enabled) emptySet() else wouldHide(context).filter {
            runCatching { dpm.setApplicationHidden(admin, it, true) }.getOrDefault(false)
        }.toSet()

        prefs(context).edit { putStringSet(KEY_HIDDEN, hidden - toShow.toSet() + newlyHidden) }
        if (toShow.isNotEmpty() || newlyHidden.isNotEmpty()) AppRepository.invalidateCache()
    }
}

/**
 * Install waiting period: a newly installed app is suspended until the delay passes. Installs
 * and updates still work, so apps keep their security updates.
 */
object InstallDelay {
    private const val PREFS = "install_delay"
    private const val PENDING_PREFS = "install_delay_pending"
    private const val KEY_ENABLED = "enabled"
    private const val KEY_HOURS = "hours"
    val HOUR_CHOICES = listOf(1, 24, 72)

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private fun pending(context: Context) = context.getSharedPreferences(PENDING_PREFS, Context.MODE_PRIVATE)

    fun isEnabled(context: Context) = prefs(context).getBoolean(KEY_ENABLED, false)
    fun hours(context: Context) = prefs(context).getInt(KEY_HOURS, 24)
    fun setHours(context: Context, hours: Int) = prefs(context).edit { putInt(KEY_HOURS, hours) }

    fun setEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit { putBoolean(KEY_ENABLED, enabled) }
        if (!enabled) release(context, pending(context).all.keys)
    }

    fun onPackageAdded(context: Context, pkg: String) {
        if (!isEnabled(context) || EssentialApps.contains(context, pkg)) return
        val dpm = DeviceAdmin.policyManager
        if (!dpm.isAdminActive(DeviceAdmin.component)) return
        val failed = dpm.setPackagesSuspended(DeviceAdmin.component, arrayOf(pkg), true)
        // ponytail: wall clock, so a changed system clock ends the wait early. Turn on the
        // "date and time" system restriction in the Restrictions tab to close that.
        if (failed.isEmpty()) {
            pending(context).edit { putLong(pkg, System.currentTimeMillis() + hours(context) * 3_600_000L) }
            SuspensionLogRepository.log(context, pkg, SuspensionReason.NEW_INSTALL)
            AppRepository.invalidateCache()
        }
    }

    /** Releases apps whose wait is over. Called when the service connects and when the screen turns on. */
    fun sync(context: Context) {
        val now = System.currentTimeMillis()
        release(context, pending(context).all.filterValues { (it as? Long ?: 0L) <= now }.keys)
    }

    private fun release(context: Context, packages: Set<String>) {
        if (packages.isEmpty()) return
        // Another rule may have suspended the app since (its entry is then the newest in the
        // suspension history); that rule decides, so leave the app alone.
        val logs = SuspensionLogRepository.getLogs(context)
        val mine = packages.filter { pkg ->
            logs.firstOrNull { it.packageName == pkg }?.reason == SuspensionReason.NEW_INSTALL &&
                !AppRepository.isManuallySuspended(pkg)
        }
        val dpm = DeviceAdmin.policyManager
        if (mine.isNotEmpty() && dpm.isAdminActive(DeviceAdmin.component)) {
            dpm.setPackagesSuspended(DeviceAdmin.component, mine.toTypedArray(), false)
            AppRepository.invalidateCache()
        }
        pending(context).edit { packages.forEach { remove(it) } }
    }

    fun describe(context: Context, pkg: String): String? {
        val until = pending(context).getLong(pkg, 0L).takeIf { it > 0L } ?: return null
        val time = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(until))
        return "New install, available $time"
    }
}
