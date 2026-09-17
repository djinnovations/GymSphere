package com.djphy.gymsphere.features.members.data.repository

import com.djphy.gymsphere.core.network.supabase
import com.djphy.gymsphere.core.session.SessionManager
import com.djphy.gymsphere.features.members.data.model.MemberDto
import com.djphy.gymsphere.features.members.data.model.MemberInsertDto
import io.github.jan.supabase.postgrest.from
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

    suspend fun addMember(member: MemberInsertDto): MemberDto {
        return supabase
            .from("members")
            .insert(member) {
                select()
            }
            .decodeSingle()
    }
}
