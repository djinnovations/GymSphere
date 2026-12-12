package com.djphy.gymsphere.features.attendance.data

import com.djphy.gymsphere.features.attendance.AttendanceMember
import com.djphy.gymsphere.features.attendance.AttendanceStatus

/**
 * Converts Supabase rows into the models the UI shows.
 * Pure Kotlin (no java.*), so it works in commonMain.
 * Times are already formatted by Supabase in India time.
 */
class AttendanceMapper {

    fun toMember(dto: TodayAttendanceDto) = AttendanceMember(
        id = dto.attendanceId.toString(),
        name = dto.fullName ?: UNKNOWN_NAME,
        time = dto.checkInTime.orEmpty(),
        status = toStatus(dto.status),
        avatarUrl = dto.avatarUrl
    )

    fun toMember(dto: AtRiskMemberDto) = AttendanceMember(
        id = dto.memberId,
        name = dto.fullName ?: UNKNOWN_NAME,
        time = formatLastVisit(dto.daysSinceVisit),
        status = toStatus(dto.status),
        avatarUrl = dto.avatarUrl
    )

    fun toStatus(raw: String?): AttendanceStatus =
        AttendanceStatus.entries.firstOrNull { it.name.equals(raw, ignoreCase = true) }
            ?: AttendanceStatus.Pending

    private fun formatLastVisit(days: Int?): String = when (days) {
        null -> "Never visited"
        1 -> "1 day ago"
        else -> "$days days ago"
    }

    private companion object {
        const val UNKNOWN_NAME = "Unknown member"
    }
}