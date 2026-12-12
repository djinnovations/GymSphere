package com.djphy.gymsphere.features.attendance.data

import com.djphy.gymsphere.features.attendance.AttendanceMember
import com.djphy.gymsphere.features.attendance.AttendanceStatus

/**
 * What the attendance screen needs from the backend.
 * The ViewModel only knows this interface, so you can swap Supabase
 * for something else (or a fake for tests) without touching the UI.
 */
interface AttendanceRepository {
    suspend fun getTodayAttendance(): List<AttendanceMember>
    suspend fun getAtRiskMembers(): List<AttendanceMember>
    suspend fun checkIn(identifier: String): CheckInResult
}

sealed interface CheckInResult {
    data class Success(
        val memberName: String,
        val status: AttendanceStatus,
        val alreadyCheckedIn: Boolean
    ) : CheckInResult

    data object MemberNotFound : CheckInResult
}
