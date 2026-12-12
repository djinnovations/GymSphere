package com.djphy.gymsphere.features.attendance

// Shared models used by both the data layer and the UI.

enum class AttendanceStatus {
    Active, Expired, Pending
}

data class AttendanceMember(
    val id: String,
    val name: String,
    val time: String,          // "08:42 AM" for today, "9 days ago" for at-risk
    val status: AttendanceStatus,
    val avatarUrl: String? = null
)
