package com.blitzlabx.hatseqr.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.OpenInBrowser
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blitzlabx.hatseqr.domain.model.AppSettings
import com.blitzlabx.hatseqr.ui.components.LightningBoltMark
import com.blitzlabx.hatseqr.ui.theme.DangerRed
import com.blitzlabx.hatseqr.ui.theme.EmeraldNeon
import com.blitzlabx.hatseqr.ui.theme.ObsidianBg
import com.blitzlabx.hatseqr.ui.theme.ObsidianCard
import com.blitzlabx.hatseqr.ui.theme.ObsidianCardBorder
import com.blitzlabx.hatseqr.ui.theme.ObsidianCardElevated
import com.blitzlabx.hatseqr.ui.theme.TextMuted
import com.blitzlabx.hatseqr.ui.theme.TextOnEmerald
import com.blitzlabx.hatseqr.ui.theme.TextPrimary
import com.blitzlabx.hatseqr.ui.theme.TextSecondary
import com.example.R

@Composable
fun SettingsScreen(
    settings: AppSettings,
    historyCount: Int,
    bottomBarReservedHeight: Dp,
    onToggleHaptic: (Boolean) -> Unit,
    onToggleBeep: (Boolean) -> Unit,
    onToggleAutoCopy: (Boolean) -> Unit,
    onToggleAutoOpen: (Boolean) -> Unit,
    onToggleSaveHistory: (Boolean) -> Unit,
    onClearAllHistory: () -> Unit
) {
    var showClearDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(
                start = 20.dp,
                end = 20.dp,
                top = 16.dp,
                bottom = bottomBarReservedHeight + 20.dp
            )
            .testTag("settings_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(22.dp))

            SettingsSectionHeader(stringResource(R.string.settings_section_scanner))
            Spacer(modifier = Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(ObsidianCard)
                    .border(1.dp, ObsidianCardBorder, RoundedCornerShape(18.dp))
            ) {
                SettingsToggleRow(
                    icon = Icons.Outlined.Vibration,
                    title = stringResource(R.string.settings_haptic_title),
                    subtitle = stringResource(R.string.settings_haptic_desc),
                    checked = settings.hapticEnabled,
                    testTag = "setting_haptic_switch",
                    onCheckedChange = onToggleHaptic
                )
                HorizontalDivider(color = ObsidianCardBorder, thickness = 1.dp)
                SettingsToggleRow(
                    icon = Icons.Outlined.VolumeUp,
                    title = stringResource(R.string.settings_beep_title),
                    subtitle = stringResource(R.string.settings_beep_desc),
                    checked = settings.beepEnabled,
                    testTag = "setting_beep_switch",
                    onCheckedChange = onToggleBeep
                )
                HorizontalDivider(color = ObsidianCardBorder, thickness = 1.dp)
                SettingsToggleRow(
                    icon = Icons.Outlined.ContentCopy,
                    title = stringResource(R.string.settings_auto_copy_title),
                    subtitle = stringResource(R.string.settings_auto_copy_desc),
                    checked = settings.autoCopy,
                    testTag = "setting_auto_copy_switch",
                    onCheckedChange = onToggleAutoCopy
                )
                HorizontalDivider(color = ObsidianCardBorder, thickness = 1.dp)
                SettingsToggleRow(
                    icon = Icons.Outlined.OpenInBrowser,
                    title = stringResource(R.string.settings_auto_open_title),
                    subtitle = stringResource(R.string.settings_auto_open_desc),
                    checked = settings.autoOpenUrls,
                    testTag = "setting_auto_open_switch",
                    onCheckedChange = onToggleAutoOpen
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            SettingsSectionHeader(stringResource(R.string.settings_section_privacy))
            Spacer(modifier = Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(ObsidianCard)
                    .border(1.dp, ObsidianCardBorder, RoundedCornerShape(18.dp))
            ) {
                SettingsToggleRow(
                    icon = Icons.Outlined.History,
                    title = stringResource(R.string.settings_save_history_title),
                    subtitle = stringResource(R.string.settings_save_history_desc),
                    checked = settings.saveHistory,
                    testTag = "setting_save_history_switch",
                    onCheckedChange = onToggleSaveHistory
                )
                HorizontalDivider(color = ObsidianCardBorder, thickness = 1.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = historyCount > 0) { showClearDialog = true }
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .testTag("setting_clear_history_row"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(ObsidianCardElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = null,
                            tint = if (historyCount > 0) DangerRed else TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.settings_clear_history_title),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Medium
                            ),
                            color = if (historyCount > 0) TextPrimary else TextMuted
                        )
                        Text(
                            text = stringResource(R.string.settings_clear_history_count, historyCount),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            SettingsSectionHeader(stringResource(R.string.settings_section_about))
            Spacer(modifier = Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(ObsidianCard)
                    .border(1.dp, ObsidianCardBorder, RoundedCornerShape(18.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(EmeraldNeon.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = EmeraldNeon,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.settings_privacy_note),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.weight(1f)
                    )
                }
                HorizontalDivider(color = ObsidianCardBorder, thickness = 1.dp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.settings_version_label),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = TextPrimary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LightningBoltMark(color = EmeraldNeon, size = 14.dp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${stringResource(R.string.splash_by_prefix)}${stringResource(R.string.splash_by_brand)}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = ObsidianCard,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = {
                Text(
                    text = stringResource(R.string.history_clear_dialog_title),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.history_clear_dialog_message),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showClearDialog = false
                    onClearAllHistory()
                }) {
                    Text(stringResource(R.string.action_clear), color = DangerRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(stringResource(R.string.action_cancel), color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium.copy(
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.6.sp
        ),
        color = EmeraldNeon,
        modifier = Modifier.padding(start = 4.dp)
    )
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(ObsidianCardElevated),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (checked) EmeraldNeon else TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = TextOnEmerald,
                checkedTrackColor = EmeraldNeon,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = ObsidianCardElevated,
                uncheckedBorderColor = Color(0xFF2D3631)
            )
        )
    }
}
