package com.djphy.gymsphere.features.attendance.ui

import com.djphy.gymsphere.features.attendance.AttendanceMember

enum class AttendanceTab {
    Recent, AtRisk
}

data class AttendanceUiState(
    val recentAttendance: List<AttendanceMember> = emptyList(),
    val atRiskAttendance: List<AttendanceMember> = emptyList(),
    val selectedTab: AttendanceTab = AttendanceTab.Recent,
    val memberIdInput: String = "",
    val isLoading: Boolean = false,
    val isCheckingIn: Boolean = false,
    val userMessage: String? = null   // shown once in a Snackbar
)
