package com.djphy.gymsphere.features.attendance.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.djphy.gymsphere.core.designsystem.*
import com.djphy.gymsphere.features.attendance.*
import com.djphy.gymsphere.features.dashboard.ui.DashboardBottomNavigation

@Composable
fun AttendanceScreen(
    viewModel: AttendanceViewModel = viewModel(),
    onNavigateToDashboard: () -> Unit = {},
    onNavigateToReports: () -> Unit = {},
    onNavigateToMembers: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            AttendanceTopBar()
        },
        bottomBar = {
            DashboardBottomNavigation(
                currentRoute = "QR",
                onHomeClick = onNavigateToDashboard,
                onReportsClick = onNavigateToReports,
                onMembersClick = onNavigateToMembers
            )
        },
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
            item {
                AttendanceHeader()
            }
            item {
                ScannerSection(onQrScanned = viewModel::onQrScanned)
            }
            item {
                ManualEntrySection(
                    value = uiState.memberIdInput,
                    onValueChange = viewModel::onMemberIdInputChange,
                    onConfirmCheckIn = viewModel::onConfirmCheckIn
                )
            }
            item {
                AttendanceListSection(
                    uiState = uiState,
                    onTabSelected = viewModel::onTabSelected
                )
            }
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceTopBar() {
    TopAppBar(
        title = {
            // Title removed as requested
        },
        actions = {
            IconButton(onClick = {}) {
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
fun AttendanceHeader() {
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

@Composable
fun ScannerSection(onQrScanned: (String) -> Unit) {
    GymSphereCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
            .clickable { onQrScanned("88421") } // Simulating scan
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .background(Color(0xFFF8F9FE), RoundedCornerShape(12.dp))
                .border(
                    width = 1.dp,
                    color = Color.LightGray.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            // Inner scanner frame
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .border(
                        width = 1.dp,
                        color = Color(0xFFD0E2FB),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(2.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        Icons.Default.QrCodeScanner,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = Color.Gray.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Align QR Code within frame",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = Color.DarkGray
                    )
                    Text(
                        "Scanning automatically starts when code is detected",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ManualEntrySection(
    value: String,
    onValueChange: (String) -> Unit,
    onConfirmCheckIn: () -> Unit
) {
    GymSphereCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                Text(
                    "Manual Entry",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Enter member ID or phone number to check-in manually",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Member ID or Phone",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    placeholder = {
                        Text("e.g. 12345 or 555-0123", color = Color.Gray)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFF8F9FE),
                        unfocusedContainerColor = Color(0xFFF8F9FE),
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f)
                    ),
                    singleLine = true
                )
            }

            GymSphereButton(
                onClick = onConfirmCheckIn,
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.Login,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Confirm Check-in", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AttendanceListSection(
    uiState: AttendanceUiState,
    onTabSelected: (AttendanceTab) -> Unit
) {
    GymSphereCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Today's Attendance",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                AttendanceToggle(
                    selectedTab = uiState.selectedTab,
                    onTabSelected = onTabSelected
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            val members = if (uiState.selectedTab == AttendanceTab.Recent) {
                uiState.recentAttendance
            } else {
                uiState.atRiskAttendance
            }

            members.forEach { member ->
                AttendanceItem(member)
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )
            }

            TextButton(
                onClick = {},
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("View All", color = Color.Gray)
            }

            if (uiState.selectedTab == AttendanceTab.AtRisk) {
                Spacer(modifier = Modifier.height(8.dp))
                GymSphereButton(
                    onClick = {},
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Send Bulk Reminder")
                }
            }
        }
    }
}

@Composable
fun AttendanceToggle(
    selectedTab: AttendanceTab,
    onTabSelected: (AttendanceTab) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.LightGray.copy(alpha = 0.2f),
        modifier = Modifier.padding(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ToggleItem(
                text = "Recent",
                isSelected = selectedTab == AttendanceTab.Recent,
                onClick = { onTabSelected(AttendanceTab.Recent) }
            )
            ToggleItem(
                text = "At-Risk\n(7+ Days)",
                isSelected = selectedTab == AttendanceTab.AtRisk,
                onClick = { onTabSelected(AttendanceTab.AtRisk) }
            )
        }
    }
}

@Composable
fun ToggleItem(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) Color.White else Color.Transparent,
        modifier = Modifier.clickable { onClick() },
        shadowElevation = if (isSelected) 2.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (text.contains("At-Risk") && !isSelected) {
                Box(
                    modifier = Modifier
                        .size(width = 4.dp, height = 8.dp)
                        .background(ExpiredRed, RoundedCornerShape(2.dp))
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) Color.Black else Color.DarkGray,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
fun AttendanceItem(member: AttendanceMember) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.LightGray),
            contentAlignment = Alignment.Center
        ) {
            if (member.avatarUrl != null) {
                // Image loading placeholder
                Text(member.name.take(1))
            } else {
                Text(member.name.take(1))
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(member.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.Gray)
                Spacer(modifier = Modifier.width(4.dp))
                Text(member.time, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }
        }
        
        val badgeColors = when (member.status) {
            AttendanceStatus.Active -> Triple(ActiveGreen.copy(alpha = 0.1f), ActiveGreen, Icons.Default.CheckCircle)
            AttendanceStatus.Expired -> Triple(ExpiredRed.copy(alpha = 0.1f), ExpiredRed, Icons.Default.Warning)
            AttendanceStatus.Pending -> Triple(Color.LightGray.copy(alpha = 0.3f), Color.Gray, Icons.Default.Schedule)
        }

        Surface(
            shape = RoundedCornerShape(4.dp),
            color = badgeColors.first
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    badgeColors.third,
                    contentDescription = null,
                    tint = badgeColors.second,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    member.status.name,
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeColors.second
                )
            }
        }
    }
}
