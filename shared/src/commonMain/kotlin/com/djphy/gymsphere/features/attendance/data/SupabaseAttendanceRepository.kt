package com.djphy.gymsphere.features.attendance.data

import com.djphy.gymsphere.features.attendance.AttendanceMember
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.exceptions.RestException
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** Supabase implementation. Only this class knows table / view names. */
class SupabaseAttendanceRepository(
    private val supabase: SupabaseClient,
    private val mapper: AttendanceMapper = AttendanceMapper()
) : AttendanceRepository {

    override suspend fun getTodayAttendance(): List<AttendanceMember> =
        supabase.from(TODAY_VIEW)
            .select { order("checked_in_at", Order.DESCENDING) }
            .decodeList<TodayAttendanceDto>()
            .map(mapper::toMember)

    override suspend fun getAtRiskMembers(): List<AttendanceMember> =
        supabase.from(AT_RISK_VIEW)
            .select { order("last_check_in", Order.ASCENDING) }
            .decodeList<AtRiskMemberDto>()
            .map(mapper::toMember)

    override suspend fun checkIn(identifier: String): CheckInResult = try {
        val row = supabase.postgrest
            .rpc(CHECK_IN_FUNCTION, buildJsonObject { put("p_identifier", identifier) })
            .decodeList<CheckInDto>()
            .first()

        CheckInResult.Success(
            memberName = row.fullName ?: "Member",
            status = mapper.toStatus(row.status),
            alreadyCheckedIn = row.alreadyCheckedIn
        )
    } catch (e: RestException) {
        if (e.message?.contains(MEMBER_NOT_FOUND) == true) CheckInResult.MemberNotFound else throw e
    }

    private companion object {
        const val TODAY_VIEW = "today_attendance"
        const val AT_RISK_VIEW = "at_risk_members"
        const val CHECK_IN_FUNCTION = "check_in_member"
        const val MEMBER_NOT_FOUND = "MEMBER_NOT_FOUND"
    }
}
