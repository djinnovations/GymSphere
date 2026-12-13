package com.djphy.gymsphere.features.attendance.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.djphy.gymsphere.core.designsystem.ExpiredRed
import com.djphy.gymsphere.core.designsystem.GymSphereButton
import com.djphy.gymsphere.core.designsystem.GymSphereCard
import com.djphy.gymsphere.features.attendance.ui.AttendanceTab
import com.djphy.gymsphere.features.attendance.ui.AttendanceUiState

private const val COLLAPSED_COUNT = 5

@Composable
fun AttendanceListSection(
    uiState: AttendanceUiState,
    onTabSelected: (AttendanceTab) -> Unit,
    onSendBulkReminder: () -> Unit
) {
    var showAll by rememberSaveable { mutableStateOf(false) }

    val isRecentTab = uiState.selectedTab == AttendanceTab.Recent
    val members = if (isRecentTab) uiState.recentAttendance else uiState.atRiskAttendance
    val visibleMembers = if (showAll) members else members.take(COLLAPSED_COUNT)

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

            when {
                uiState.isLoading && members.isEmpty() -> {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(vertical = 24.dp)
                    )
                }
                members.isEmpty() -> {
                    Text(
                        text = if (isRecentTab) "No check-ins yet today" else "Everyone visited this week",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp)
                    )
                }
                else -> {
                    visibleMembers.forEach { member ->
                        AttendanceItem(member)
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                    }
                }
            }

            if (members.size > COLLAPSED_COUNT) {
                TextButton(
                    onClick = { showAll = !showAll },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(if (showAll) "Show Less" else "View All (${members.size})", color = Color.Gray)
                }
            }

            if (!isRecentTab && members.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                GymSphereButton(
                    onClick = onSendBulkReminder,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Send Bulk Reminder")
                }
            }
        }
    }
}

@Composable
private fun AttendanceToggle(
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
                showRiskDot = false,
                onClick = { onTabSelected(AttendanceTab.Recent) }
            )
            ToggleItem(
                text = "At-Risk\n(7+ Days)",
                isSelected = selectedTab == AttendanceTab.AtRisk,
                showRiskDot = true,
                onClick = { onTabSelected(AttendanceTab.AtRisk) }
            )
        }
    }
}

@Composable
private fun ToggleItem(
    text: String,
    isSelected: Boolean,
    showRiskDot: Boolean,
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
            if (showRiskDot && !isSelected) {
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
