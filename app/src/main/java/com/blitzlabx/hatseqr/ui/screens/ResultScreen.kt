package com.blitzlabx.hatseqr.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blitzlabx.hatseqr.domain.model.QrPayloadParser
import com.blitzlabx.hatseqr.domain.model.ScanType
import com.blitzlabx.hatseqr.scanner.FeedbackHelper
import com.blitzlabx.hatseqr.ui.components.SuccessCelebrationBadge
import com.blitzlabx.hatseqr.ui.theme.DangerRed
import com.blitzlabx.hatseqr.ui.theme.EmeraldNeon
import com.blitzlabx.hatseqr.ui.theme.ObsidianBg
import com.blitzlabx.hatseqr.ui.theme.ObsidianButtonBorder
import com.blitzlabx.hatseqr.ui.theme.ObsidianCard
import com.blitzlabx.hatseqr.ui.theme.ObsidianCardBorder
import com.blitzlabx.hatseqr.ui.theme.ObsidianCardElevated
import com.blitzlabx.hatseqr.ui.theme.TextMuted
import com.blitzlabx.hatseqr.ui.theme.TextOnEmerald
import com.blitzlabx.hatseqr.ui.theme.TextPrimary
import com.blitzlabx.hatseqr.ui.theme.TextSecondary
import com.example.R
import kotlinx.coroutines.delay

@Composable
fun ResultScreen(
    rawValue: String,
    fromHistory: Boolean,
    recordId: Long,
    bottomBarReservedHeight: Dp,
    onScanAgain: () -> Unit,
    onDeleteRecord: (Long) -> Unit
) {
    val context = LocalContext.current
    val parsed = remember(rawValue) { QrPayloadParser.parse(rawValue) }
    var copiedJustNow by remember { mutableStateOf(false) }
    var showFullContentDialog by remember { mutableStateOf(false) }

    LaunchedEffect(copiedJustNow) {
        if (copiedJustNow) {
            delay(2000L)
            copiedJustNow = false
        }
    }

    val openActionLabel = when (parsed.scanType) {
        ScanType.URL, ScanType.GEO -> stringResource(R.string.result_open_link)
        ScanType.EMAIL -> stringResource(R.string.result_send_email)
        ScanType.PHONE -> stringResource(R.string.result_call_number)
        ScanType.WIFI, ScanType.TEXT -> stringResource(R.string.result_search_text)
    }

    val copyActionLabel = if (parsed.scanType == ScanType.URL) {
        stringResource(R.string.result_copy_link)
    } else {
        stringResource(R.string.result_copy_text)
    }

    val noAppMsg = stringResource(R.string.result_no_app_error)

    val launchPrimaryAction = {
        val targetUri = parsed.launchTarget?.let(Uri::parse) ?: Uri.parse(
            "https://www.google.com/search?q=${Uri.encode(parsed.rawValue)}"
        )
        val intentAction = when (parsed.scanType) {
            ScanType.PHONE -> Intent.ACTION_DIAL
            ScanType.EMAIL -> Intent.ACTION_SENDTO
            else -> Intent.ACTION_VIEW
        }
        try {
            context.startActivity(Intent(intentAction, targetUri))
        } catch (_: Exception) {
            Toast.makeText(context, noAppMsg, Toast.LENGTH_SHORT).show()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("result_screen")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            EmeraldNeon.copy(alpha = 0.14f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = bottomBarReservedHeight)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (fromHistory && recordId > 0L) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(
                        onClick = {
                            onDeleteRecord(recordId)
                            onScanAgain()
                        },
                        modifier = Modifier.testTag("result_delete_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = stringResource(R.string.result_delete_item),
                            tint = DangerRed
                        )
                    }
                }
            }

            SuccessCelebrationBadge()

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.result_title),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(R.string.result_subtitle),
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                color = TextMuted
            )

            Spacer(modifier = Modifier.height(26.dp))

            Row(
                modifier = Modifier
                    .widthIn(max = 440.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(ObsidianCard)
                    .border(1.dp, ObsidianCardBorder, RoundedCornerShape(16.dp))
                    .clickable { showFullContentDialog = true }
                    .padding(horizontal = 14.dp, vertical = 14.dp)
                    .testTag("result_payload_card"),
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
                        imageVector = when (parsed.scanType) {
                            ScanType.URL -> Icons.Rounded.Link
                            ScanType.EMAIL -> Icons.Rounded.Email
                            ScanType.PHONE -> Icons.Rounded.Phone
                            ScanType.WIFI -> Icons.Rounded.Wifi
                            ScanType.GEO -> Icons.Rounded.LocationOn
                            ScanType.TEXT -> Icons.Outlined.Description
                        },
                        contentDescription = null,
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = parsed.displayValue,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = { launchPrimaryAction() },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = openActionLabel,
                        tint = TextSecondary,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = { launchPrimaryAction() },
                modifier = Modifier
                    .widthIn(max = 440.dp)
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("result_open_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldNeon,
                    contentColor = TextOnEmerald
                ),
                contentPadding = PaddingValues(horizontal = 20.dp)
            ) {
                Text(
                    text = openActionLabel,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = {
                    FeedbackHelper.copyToClipboard(context, "Haste QR", parsed.rawValue)
                    copiedJustNow = true
                },
                modifier = Modifier
                    .widthIn(max = 440.dp)
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("result_copy_button"),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    1.dp,
                    if (copiedJustNow) EmeraldNeon else ObsidianButtonBorder
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = ObsidianCard,
                    contentColor = if (copiedJustNow) EmeraldNeon else TextPrimary
                )
            ) {
                AnimatedContent(targetState = copiedJustNow, label = "copy_state") { copied ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (copied) Icons.Rounded.Check else Icons.Outlined.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (copied) stringResource(R.string.result_copied) else copyActionLabel,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onScanAgain,
                modifier = Modifier
                    .widthIn(max = 440.dp)
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("result_scan_again_button"),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, ObsidianButtonBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = ObsidianCard,
                    contentColor = TextPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(
                        if (fromHistory) R.string.result_back_to_history else R.string.result_scan_again
                    ),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }
    }

    if (showFullContentDialog) {
        AlertDialog(
            onDismissRequest = { showFullContentDialog = false },
            containerColor = ObsidianCard,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = {
                Text(
                    text = stringResource(R.string.result_full_content_title),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = parsed.rawValue,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    FeedbackHelper.copyToClipboard(context, "Haste QR", parsed.rawValue)
                    copiedJustNow = true
                    showFullContentDialog = false
                }) {
                    Text(copyActionLabel, color = EmeraldNeon)
                }
            },
            dismissButton = {
                TextButton(onClick = { showFullContentDialog = false }) {
                    Text(stringResource(R.string.result_close), color = TextSecondary)
                }
            }
        )
    }
}
