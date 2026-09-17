package com.djphy.gymsphere.features.attendance

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AttendanceStatus {
    Active, Expired, Pending
}

data class AttendanceMember(
    val id: String,
    val name: String,
    val time: String,
    val status: AttendanceStatus,
    val avatarUrl: String? = null
)

data class AttendanceUiState(
    val recentAttendance: List<AttendanceMember> = listOf(
        AttendanceMember("1", "Marcus Vance", "08:42 AM", AttendanceStatus.Active),
        AttendanceMember("2", "Sarah Jenkins", "08:15 AM", AttendanceStatus.Active),
        AttendanceMember("3", "David Lee", "07:50 AM", AttendanceStatus.Expired),
        AttendanceMember("4", "Michael Torres", "07:30 AM", AttendanceStatus.Pending)
    ),
    val atRiskAttendance: List<AttendanceMember> = listOf(
        AttendanceMember("5", "Elena Rostova", "7 Days ago", AttendanceStatus.Expired),
        AttendanceMember("6", "John Doe", "10 Days ago", AttendanceStatus.Expired)
    ),
    val selectedTab: AttendanceTab = AttendanceTab.Recent,
    val memberIdInput: String = ""
)

enum class AttendanceTab {
    Recent, AtRisk
}

class AttendanceViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AttendanceUiState())
    val uiState: StateFlow<AttendanceUiState> = _uiState.asStateFlow()

    fun onTabSelected(tab: AttendanceTab) {
        _uiState.value = _uiState.value.copy(selectedTab = tab)
    }

    fun onMemberIdInputChange(input: String) {
        _uiState.value = _uiState.value.copy(memberIdInput = input)
    }

    fun onConfirmCheckIn() {
        // Logic to confirm check-in would go here
        // For now, let's just clear the input
        _uiState.value = _uiState.value.copy(memberIdInput = "")
    }

    fun onQrScanned(code: String) {
        // Simulate auto-fill on QR scan
        _uiState.value = _uiState.value.copy(memberIdInput = code)
    }
}
