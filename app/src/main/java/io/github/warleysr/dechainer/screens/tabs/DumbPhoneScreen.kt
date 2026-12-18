package io.github.warleysr.dechainer.screens.tabs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.warleysr.dechainer.R
import io.github.warleysr.dechainer.data.AllowlistMode
import io.github.warleysr.dechainer.data.AppRepository
import io.github.warleysr.dechainer.data.EssentialApps
import io.github.warleysr.dechainer.data.InstallDelay
import io.github.warleysr.dechainer.models.AppItem
import io.github.warleysr.dechainer.screens.common.AppPickerDialog
import io.github.warleysr.dechainer.screens.common.RecoveryGateDialog
import io.github.warleysr.dechainer.screens.common.rememberRecoveryGate
import io.github.warleysr.dechainer.security.SecurityManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Settings that turn the phone into a "dumb phone". Making a setting stricter is free;
 * making it looser needs the recovery code.
 */
@Composable
fun DumbPhoneScreen() {
    val context = LocalContext.current.applicationContext
    val recoveryGate = rememberRecoveryGate()

    var allowlistOn by remember { mutableStateOf(AllowlistMode.isEnabled(context)) }
    var approved by remember { mutableStateOf(AllowlistMode.approved(context)) }
    var delayOn by remember { mutableStateOf(InstallDelay.isEnabled(context)) }
    var delayHours by remember { mutableIntStateOf(InstallDelay.hours(context)) }
    var ratingOn by remember { mutableStateOf(SecurityManager.isRatingCheckEnabled(context)) }
    var browserSuspendOn by remember { mutableStateOf(SecurityManager.isEmbeddedBrowserSuspendEnabled(context)) }
    var showPicker by remember { mutableStateOf(false) }
    var essential by remember { mutableStateOf(EssentialApps.get(context)) }
    var showEssentialPicker by remember { mutableStateOf(false) }
    var confirmHideCount by remember { mutableStateOf<Int?>(null) }

    // Hidden apps must stay in the list, or an app hidden by the mode could never be approved.
    val apps by produceState<List<AppItem>?>(null, allowlistOn) {
        value = withContext(Dispatchers.IO) { AppRepository.getApps(forceRefresh = true) }
    }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Text(
                stringResource(R.string.dumb_phone_explanation),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(16.dp)
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
        }
        item {
            ListItem(
                headlineContent = { Text(stringResource(R.string.essential_apps, essential.size)) },
                supportingContent = { Text(stringResource(R.string.essential_apps_desc)) },
                modifier = Modifier.clickable { showEssentialPicker = true }
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
        }
        item {
            ListItem(
                headlineContent = { Text(stringResource(R.string.allowlist_mode)) },
                supportingContent = { Text(stringResource(R.string.allowlist_mode_desc)) },
                trailingContent = {
                    Switch(allowlistOn, onCheckedChange = { checked ->
                        if (checked) confirmHideCount = AllowlistMode.wouldHide(context).size
                        else recoveryGate.run {
                            AllowlistMode.setEnabled(context, false)
                            allowlistOn = false
                        }
                    })
                }
            )
            ListItem(
                headlineContent = { Text(stringResource(R.string.approved_apps, approved.size)) },
                supportingContent = { Text(stringResource(R.string.approved_apps_desc)) },
                modifier = Modifier.clickable { showPicker = true }
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
        }
        item {
            ListItem(
                headlineContent = { Text(stringResource(R.string.install_delay)) },
                supportingContent = { Text(stringResource(R.string.install_delay_desc)) },
                trailingContent = {
                    Switch(delayOn, onCheckedChange = { checked ->
                        val apply = {
                            InstallDelay.setEnabled(context, checked)
                            delayOn = checked
                        }
                        if (checked) apply() else recoveryGate.run { apply() }
                    })
                }
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                InstallDelay.HOUR_CHOICES.forEach { hours ->
                    FilterChip(
                        selected = delayHours == hours,
                        onClick = {
                            val apply = {
                                InstallDelay.setHours(context, hours)
                                delayHours = hours
                            }
                            if (hours >= delayHours) apply() else recoveryGate.run { apply() }
                        },
                        label = { Text(stringResource(R.string.hours_short, hours)) }
                    )
                }
            }
            HorizontalDivider(modifier = Modifier.padding(16.dp))
        }
        item {
            ListItem(
                headlineContent = { Text(stringResource(R.string.rating_check)) },
                supportingContent = { Text(stringResource(R.string.rating_check_desc)) },
                trailingContent = {
                    Switch(ratingOn, onCheckedChange = { checked ->
                        val apply = {
                            SecurityManager.setRatingCheckEnabled(context, checked)
                            ratingOn = checked
                        }
                        if (checked) apply() else recoveryGate.run { apply() }
                    })
                }
            )
            ListItem(
                headlineContent = { Text(stringResource(R.string.embedded_browser_suspend)) },
                supportingContent = { Text(stringResource(R.string.embedded_browser_suspend_desc)) },
                trailingContent = {
                    Switch(browserSuspendOn, onCheckedChange = { checked ->
                        val apply = {
                            SecurityManager.setEmbeddedBrowserSuspendEnabled(context, checked)
                            browserSuspendOn = checked
                        }
                        if (checked) apply() else recoveryGate.run { apply() }
                    })
                }
            )
        }
    }

    if (showPicker) {
        AppPickerDialog(
            apps = apps.orEmpty(),
            isLoading = apps == null,
            isSelected = { it in approved },
            onToggle = { pkg ->
                val add = pkg !in approved
                val apply = {
                    AllowlistMode.setApproved(context, pkg, add)
                    approved = AllowlistMode.approved(context)
                }
                // While the mode is on, approving an app shows it again, which is a loosening.
                if (add && allowlistOn) recoveryGate.run { apply() } else apply()
            },
            onDismiss = { showPicker = false }
        )
    }

    if (showEssentialPicker) {
        AppPickerDialog(
            apps = apps.orEmpty(),
            isLoading = apps == null,
            isSelected = { it in essential },
            onToggle = { pkg ->
                val add = pkg !in essential
                val apply = {
                    EssentialApps.set(context, pkg, add)
                    essential = EssentialApps.get(context)
                }
                // Marking an app essential exempts it from every rule, which is a loosening.
                if (add) recoveryGate.run { apply() } else apply()
            },
            onDismiss = { showEssentialPicker = false }
        )
    }

    confirmHideCount?.let { count ->
        AlertDialog(
            onDismissRequest = { confirmHideCount = null },
            title = { Text(stringResource(R.string.allowlist_mode)) },
            text = { Text(stringResource(R.string.allowlist_confirm, count)) },
            confirmButton = {
                TextButton(onClick = {
                    AllowlistMode.setEnabled(context, true)
                    allowlistOn = true
                    confirmHideCount = null
                }) { Text(stringResource(R.string.allowlist_confirm_button)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmHideCount = null }) { Text(stringResource(android.R.string.cancel)) }
            }
        )
    }

    RecoveryGateDialog(recoveryGate)
}
