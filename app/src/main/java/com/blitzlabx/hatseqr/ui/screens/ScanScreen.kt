package com.blitzlabx.hatseqr.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.TorchState
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.blitzlabx.hatseqr.scanner.QrImageDecoder
import com.blitzlabx.hatseqr.ui.components.LightningBoltMark
import com.blitzlabx.hatseqr.ui.components.ScannerViewfinderFrame
import com.blitzlabx.hatseqr.ui.theme.EmeraldNeon
import com.blitzlabx.hatseqr.ui.theme.ObsidianBg
import com.blitzlabx.hatseqr.ui.theme.ObsidianButtonBorder
import com.blitzlabx.hatseqr.ui.theme.ObsidianCard
import com.blitzlabx.hatseqr.ui.theme.ObsidianCardBorder
import com.blitzlabx.hatseqr.ui.theme.ObsidianOverlay
import com.blitzlabx.hatseqr.ui.theme.ObsidianPillBg
import com.blitzlabx.hatseqr.ui.theme.TextMuted
import com.blitzlabx.hatseqr.ui.theme.TextOnEmerald
import com.blitzlabx.hatseqr.ui.theme.TextPrimary
import com.example.R

@Composable
fun ScanScreen(
    isScanningLocked: Boolean,
    isDecodingGallery: Boolean,
    bottomBarReservedHeight: Dp,
    onQrDetected: (String) -> Unit,
    onPickGalleryImage: (Uri) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var hasRequestedOnce by remember { mutableStateOf(false) }
    var isTorchEnabled by remember { mutableStateOf(false) }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        hasRequestedOnce = true
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { onPickGalleryImage(it) }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        hasCameraPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission && !hasRequestedOnce) {
            hasRequestedOnce = true
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val cameraController = remember(context) {
        LifecycleCameraController(context).apply {
            cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
            setEnabledUseCases(CameraController.IMAGE_ANALYSIS)
        }
    }

    val barcodeScanner = remember { QrImageDecoder.createScanner() }

    LaunchedEffect(hasCameraPermission, lifecycleOwner) {
        if (hasCameraPermission) {
            val mainExecutor = ContextCompat.getMainExecutor(context)
            cameraController.setImageAnalysisAnalyzer(
                mainExecutor,
                MlKitAnalyzer(
                    listOf(barcodeScanner),
                    CameraController.COORDINATE_SYSTEM_VIEW_REFERENCED,
                    mainExecutor
                ) { result ->
                    val barcodes = result.getValue(barcodeScanner)
                    val qrValue = barcodes?.firstOrNull { !it.rawValue.isNullOrBlank() }?.rawValue
                    if (!qrValue.isNullOrBlank()) {
                        onQrDetected(qrValue)
                    }
                }
            )
            runCatching {
                cameraController.bindToLifecycle(lifecycleOwner)
            }
        }
    }

    LaunchedEffect(cameraController, hasCameraPermission) {
        if (hasCameraPermission) {
            cameraController.torchState.observe(lifecycleOwner) { state ->
                isTorchEnabled = state == TorchState.ON
            }
        }
    }

    DisposableEffect(cameraController, barcodeScanner) {
        onDispose {
            runCatching {
                cameraController.enableTorch(false)
                cameraController.unbind()
                barcodeScanner.close()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("scan_screen")
    ) {
        if (hasCameraPermission) {
            AndroidView(
                factory = { ctx ->
                    PreviewView(ctx).apply {
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                        implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                        controller = cameraController
                    }
                },
                update = { previewView ->
                    if (previewView.controller !== cameraController) {
                        previewView.controller = cameraController
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = bottomBarReservedHeight)
        ) {
            val viewfinderSize = minOf(maxWidth * 0.68f, maxHeight * 0.48f)
                .coerceIn(190.dp, 280.dp)

            if (hasCameraPermission) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val boxPx = viewfinderSize.toPx()
                    val left = (size.width - boxPx) / 2f
                    val top = (size.height - boxPx) / 2f - 18.dp.toPx()
                    val cutout = Path().apply {
                        addRoundRect(
                            RoundRect(
                                rect = Rect(
                                    offset = Offset(left, top.coerceAtLeast(0f)),
                                    size = androidx.compose.ui.geometry.Size(boxPx, boxPx)
                                ),
                                cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx())
                            )
                        )
                    }
                    clipPath(cutout, clipOp = ClipOp.Difference) {
                        drawRect(color = ObsidianOverlay)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (hasCameraPermission) {
                    Spacer(modifier = Modifier.height(12.dp))
                    ScannerViewfinderFrame(
                        isScanning = !isScanningLocked,
                        modifier = Modifier.size(viewfinderSize)
                    )
                    Spacer(modifier = Modifier.height(26.dp))

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(ObsidianPillBg)
                            .border(1.dp, ObsidianCardBorder, RoundedCornerShape(14.dp))
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QrCodeScanner,
                            contentDescription = null,
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.scan_hint_point_camera),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 13.sp,
                                lineHeight = 17.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = TextPrimary
                        )
                    }
                } else {
                    val activity = context as? Activity
                    val permanentlyDenied = hasRequestedOnce && activity != null &&
                        !ActivityCompat.shouldShowRequestPermissionRationale(
                            activity,
                            Manifest.permission.CAMERA
                        )
                    CameraPermissionCard(
                        permanentlyDenied = permanentlyDenied,
                        onRequestCamera = {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        },
                        onOpenSettings = {
                            val intent = Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", context.packageName, null)
                            )
                            context.startActivity(intent)
                        },
                        onPickGallery = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .testTag("scan_flash_button")
                    .clip(CircleShape)
                    .background(
                        if (isTorchEnabled) EmeraldNeon.copy(alpha = 0.22f)
                        else ObsidianCard.copy(alpha = 0.80f)
                    )
                    .border(
                        width = 1.dp,
                        color = if (isTorchEnabled) EmeraldNeon else ObsidianCardBorder,
                        shape = CircleShape
                    )
                    .clickable(enabled = hasCameraPermission) {
                        val next = !isTorchEnabled
                        isTorchEnabled = next
                        runCatching { cameraController.enableTorch(next) }
                    },
                contentAlignment = Alignment.Center
            ) {
                LightningBoltMark(
                    color = if (isTorchEnabled) EmeraldNeon else TextPrimary,
                    size = 20.dp
                )
            }

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .testTag("scan_gallery_button")
                    .clip(CircleShape)
                    .background(ObsidianCard.copy(alpha = 0.80f))
                    .border(1.dp, ObsidianCardBorder, CircleShape)
                    .clickable {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Image,
                    contentDescription = stringResource(R.string.scan_gallery_cd),
                    tint = TextPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        if (isDecodingGallery) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x88000000)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = EmeraldNeon)
            }
        }
    }
}

@Composable
private fun CameraPermissionCard(
    permanentlyDenied: Boolean,
    onRequestCamera: () -> Unit,
    onOpenSettings: () -> Unit,
    onPickGallery: () -> Unit
) {
    Column(
        modifier = Modifier
            .widthIn(max = 360.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(ObsidianCard)
            .border(1.dp, ObsidianCardBorder, RoundedCornerShape(24.dp))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(EmeraldNeon.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.CameraAlt,
                contentDescription = null,
                tint = EmeraldNeon,
                modifier = Modifier.size(30.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.scan_camera_permission_title),
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(
                if (permanentlyDenied) R.string.scan_camera_permission_denied_desc
                else R.string.scan_camera_permission_desc
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = if (permanentlyDenied) onOpenSettings else onRequestCamera,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("grant_camera_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = EmeraldNeon,
                contentColor = TextOnEmerald
            ),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            Text(
                text = stringResource(
                    if (permanentlyDenied) R.string.scan_open_app_settings
                    else R.string.scan_grant_camera
                ),
                style = MaterialTheme.typography.labelLarge
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
            onClick = onPickGallery,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("permission_gallery_button"),
            shape = RoundedCornerShape(14.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianButtonBorder),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary)
        ) {
            Icon(
                imageVector = Icons.Outlined.Image,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.scan_pick_from_gallery),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
            )
        }
    }
}
