package com.djphy.gymsphere.features.attendance.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.djphy.gymsphere.features.attendance.ui.components.AttendanceListSection
import com.djphy.gymsphere.features.attendance.ui.components.ManualEntrySection
import com.djphy.gymsphere.features.attendance.ui.components.ScannerSection
import com.djphy.gymsphere.features.dashboard.ui.DashboardBottomNavigation
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.djphy.gymsphere.features.attendance.AttendanceViewModel

@Composable
fun AttendanceScreen(
    viewModel: AttendanceViewModel = viewModel(factory = AttendanceViewModel.Companion.Factory),
    onNavigateToRenewals: () -> Unit = {},
    onNavigateToDashboard: () -> Unit = {},
    onNavigateToReports: () -> Unit = {},
    onNavigateToMembers: () -> Unit = {},
    onNavigateToGymProfile: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    // Camera starts OFF every time this screen opens
    var isCameraOn by remember { mutableStateOf(false) }

    // Show each message once, then clear it
    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.onMessageShown()
        }
    }

    Scaffold(
        topBar = { AttendanceTopBar(onNavigateToGymProfile) },
        bottomBar = {
            DashboardBottomNavigation(
                currentRoute = "QR",
                onHomeClick = onNavigateToDashboard,
                onReportsClick = onNavigateToReports,
                onMembersClick = onNavigateToMembers,
                onRenewalsClick = onNavigateToRenewals,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { AttendanceHeader() }
            item {
                ScannerSection(
                    isCameraOn = isCameraOn,
                    onStartCamera = { isCameraOn = true },
                    onStopCamera = { isCameraOn = false },
                    onQrScanned = viewModel::onQrScanned
                )
            }
            item {
                ManualEntrySection(
                    value = uiState.memberIdInput,
                    isCheckingIn = uiState.isCheckingIn,
                    onValueChange = viewModel::onMemberIdInputChange,
                    onConfirmCheckIn = viewModel::onConfirmCheckIn
                )
            }
            item {
                AttendanceListSection(
                    uiState = uiState,
                    onTabSelected = viewModel::onTabSelected,
                    onSendBulkReminder = viewModel::onSendBulkReminderClick
                )
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AttendanceTopBar(
    onNavigateToGymProfile: () -> Unit = {}
) {
    TopAppBar(
        title = {},
        actions = {
            IconButton(onClick = onNavigateToGymProfile) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.LightGray),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(20.dp))
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        ),
        windowInsets = WindowInsets.statusBars
    )
}

@Composable
private fun AttendanceHeader() {
    Column {
        Text(
            "QR Scan",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Member check-in & attendance tracking.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
