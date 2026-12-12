package com.djphy.gymsphere.features.attendance.scanner

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Live camera view that calls [onQrScanned] with the text inside a QR code.
 * Android: CameraX + ML Kit (QrScannerView.android.kt)
 * iOS:     AVFoundation      (QrScannerView.ios.kt)
 */
@Composable
expect fun QrScannerView(
    modifier: Modifier = Modifier,
    onQrScanned: (String) -> Unit
)