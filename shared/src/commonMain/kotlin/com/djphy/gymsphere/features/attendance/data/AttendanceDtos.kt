package com.djphy.gymsphere.features.attendance.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// These match the columns returned by the SQL views / function exactly.

@Serializable
data class TodayAttendanceDto(
    @SerialName("attendance_id") val attendanceId: Long,
    @SerialName("member_id") val memberId: String,
    @SerialName("full_name") val fullName: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("check_in_time") val checkInTime: String? = null,
    @SerialName("status") val status: String? = null
)

@Serializable
data class AtRiskMemberDto(
    @SerialName("member_id") val memberId: String,
    @SerialName("full_name") val fullName: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("days_since_visit") val daysSinceVisit: Int? = null,
    @SerialName("status") val status: String? = null
)

@Serializable
data class CheckInDto(
    @SerialName("member_id") val memberId: String,
    @SerialName("full_name") val fullName: String? = null,
    @SerialName("status") val status: String? = null,
    @SerialName("already_checked_in") val alreadyCheckedIn: Boolean
)
