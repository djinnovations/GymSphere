package com.djphy.gymsphere.features.attendance.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.djphy.gymsphere.core.designsystem.GymSphereCard
import com.djphy.gymsphere.features.attendance.scanner.QrScannerView
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

/**
 * Camera is OFF until the owner taps the card.
 * The camera is released automatically when this leaves the screen.
 */
@Composable
fun ScannerSection(
    isCameraOn: Boolean,
    onStartCamera: () -> Unit,
    onStopCamera: () -> Unit,
    onQrScanned: (String) -> Unit
) {
    GymSphereCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .clip(RoundedCornerShape(12.dp))
        ) {
            if (isCameraOn) {
                LiveScanner(onStopCamera = onStopCamera, onQrScanned = onQrScanned)
            } else {
                ScannerPlaceholder(onClick = onStartCamera)
            }
        }
    }
}

@Composable
private fun LiveScanner(
    onStopCamera: () -> Unit,
    onQrScanned: (String) -> Unit
) {
    val scanGate = remember { ScanGate() }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        QrScannerView(
            modifier = Modifier.fillMaxSize(),
            onQrScanned = { code ->
                if (scanGate.shouldAccept(code)) onQrScanned(code)
            }
        )

        // Frame drawn on top of the camera
        Box(
            modifier = Modifier
                .size(180.dp)
                .border(2.dp, Color.White.copy(alpha = 0.9f), RoundedCornerShape(12.dp))
        )

        Text(
            "Align QR Code within frame",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp)
        )

        TextButton(
            onClick = onStopCamera,
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            Text("Stop", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ScannerPlaceholder(onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FE))
            .border(1.dp, Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.QrCodeScanner,
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            "Tap to start scanning",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = Color.DarkGray
        )
        Text(
            "Camera turns off when you leave this screen",
            style = MaterialTheme.typography.labelSmall,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

/**
 * The camera sees the same QR many times per second.
 * This lets one code through, then ignores that same code for a few seconds.
 */
private class ScanGate(private val cooldown: Duration = 3.seconds) {
    private var lastCode: String? = null
    private var lastAccepted: TimeMark? = null

    fun shouldAccept(code: String): Boolean {
        val isRepeat = code == lastCode && (lastAccepted?.elapsedNow() ?: Duration.INFINITE) < cooldown
        if (isRepeat) return false
        lastCode = code
        lastAccepted = TimeSource.Monotonic.markNow()
        return true
    }
}