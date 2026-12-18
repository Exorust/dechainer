package io.github.warleysr.dechainer.data

import android.content.Context
import androidx.core.content.edit
import java.text.DateFormat
import java.util.Date

/**
 * The one place that suspends or releases apps. It skips essential apps and records why each
 * app was suspended, so the Apps tab can show the cause.
 */
object Suspender {
    enum class Reason(val label: String) {
        MANUAL("Suspended by you in the Apps tab"),
        SERVICE_STOPPED("Advanced blocking was turned off"),
        BROWSER("Browser without site-blocking support"),
        TORRENT("Torrent app"),
        RATING("Adults-only rating on the Play Store"),
        VISUAL("Visual blocking"),
        IMPULSE("Impulse lock"),
        FOCUS("Focus mode"),
        NEW_INSTALL("New install, waiting period")
    }

    private const val LOG_PREFS = "suspension_log"
    private const val ESSENTIAL_PREFS = "essential_apps"
    private const val KEY_ESSENTIAL = "packages"

    private fun log(context: Context) = context.getSharedPreferences(LOG_PREFS, Context.MODE_PRIVATE)
    private fun essentialPrefs(context: Context) =
        context.getSharedPreferences(ESSENTIAL_PREFS, Context.MODE_PRIVATE)

    /** Returns the packages the system refused to change, like DevicePolicyManager does. */
    fun set(
        context: Context, packages: Collection<String>, suspend: Boolean, reason: Reason = Reason.MANUAL
    ): Array<String> {
        val dpm = DeviceAdmin.policyManager
        val admin = DeviceAdmin.component
        if (!dpm.isAdminActive(admin)) return packages.toTypedArray()

        val targets = if (suspend) packages - essentialApps(context) else packages.toSet()
        if (targets.isEmpty()) return emptyArray()

        val failed = dpm.setPackagesSuspended(admin, targets.toTypedArray(), suspend)
        val changed = targets - failed.toSet()
        log(context).edit {
            val now = System.currentTimeMillis()
            changed.forEach { if (suspend) putString(it, "${reason.name}|$now") else remove(it) }
        }
        return failed
    }

    private fun entry(context: Context, pkg: String): Pair<Reason, Long>? {
        val parts = log(context).getString(pkg, null)?.split('|') ?: return null
        val reason = Reason.entries.find { it.name == parts[0] } ?: return null
        return reason to (parts.getOrNull(1)?.toLongOrNull() ?: 0L)
    }

    fun hasReason(context: Context, pkg: String) = log(context).contains(pkg)

    fun withReason(context: Context, reason: Reason): Set<String> =
        log(context).all.keys.filter { entry(context, it)?.first == reason }.toSet()

    /** Text for the Apps tab, for example "Focus mode, since 18 Dec 2026, 11:50". */
    fun describe(context: Context, pkg: String): String? {
        val (reason, since) = entry(context, pkg) ?: return null
        val time = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(since))
        return "${reason.label}, since $time"
    }

    fun essentialApps(context: Context): Set<String> =
        essentialPrefs(context).getStringSet(KEY_ESSENTIAL, emptySet()) ?: emptySet()

    fun isEssential(context: Context, pkg: String) = pkg in essentialApps(context)

    /** An essential app is never suspended or hidden. Marking one also releases it. */
    fun setEssential(context: Context, pkg: String, essential: Boolean) {
        val current = essentialApps(context)
        essentialPrefs(context).edit {
            putStringSet(KEY_ESSENTIAL, if (essential) current + pkg else current - pkg)
        }
        if (essential) set(context, listOf(pkg), false)
    }
}
