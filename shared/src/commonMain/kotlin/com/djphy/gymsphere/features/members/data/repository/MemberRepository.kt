package com.djphy.gymsphere.features.members.data.repository

import com.djphy.gymsphere.core.network.supabase
import com.djphy.gymsphere.core.session.SessionManager
import com.djphy.gymsphere.features.members.data.model.MemberDto
import com.djphy.gymsphere.features.members.data.model.MemberInsertDto
import com.djphy.gymsphere.features.members.data.model.MemberOverviewDto
import com.djphy.gymsphere.features.members.data.model.MemberUpdateDto
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MemberRepository {
    suspend fun testConnection(): Boolean {
        return try {
            supabase.from("members").select {
                limit(1)
            }
            true
        } catch (e: Exception) {
            println("Supabase Connection Error: ${e.message}")
            false
        }
    }

    suspend fun getAllMembers(): List<MemberDto> {
        return withContext(Dispatchers.Default) {
            val gymId = SessionManager.gymId
            supabase.from("members").select {
                filter {
                    if (gymId != null) {
                        eq("gym_id", gymId)
                    }
                }
            }.decodeList<MemberDto>()
        }
    }

    /** Members screen list: real status, days left and last visit (from the member_overview view). */
    suspend fun getMemberOverview(): List<MemberOverviewDto> {
        val gymId = SessionManager.gymId ?: return emptyList()
        return supabase.from("member_overview").select {
            filter { eq("gym_id", gymId) }
            order("name", Order.ASCENDING)
        }.decodeList<MemberOverviewDto>()
    }

    /** One member from the member_overview view (for Member Details). */
    suspend fun getMemberOverview(memberId: String): MemberOverviewDto? =
        supabase.from("member_overview").select {
            filter { eq("id", memberId) }
            limit(1)
        }.decodeList<MemberOverviewDto>().firstOrNull()

    /** Full member row (for Edit Member). */
    suspend fun getMember(memberId: String): MemberDto? =
        supabase.from("members").select {
            filter { eq("id", memberId) }
            limit(1)
        }.decodeList<MemberDto>().firstOrNull()

    suspend fun updateMember(memberId: String, update: MemberUpdateDto) {
        supabase.from("members").update(update) {
            filter { eq("id", memberId) }
        }
    }

    suspend fun addMember(member: MemberInsertDto): MemberDto {
        return supabase
            .from("members")
            .insert(member) {
                select()
            }
            .decodeSingle()
    }
}