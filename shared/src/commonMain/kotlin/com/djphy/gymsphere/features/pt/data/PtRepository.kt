package com.djphy.gymsphere.features.pt.data

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

// ------------------------------------------------------------------ models

/** A member's PT package with live session counts (from the pt_package_overview view). */
@Serializable
data class PtPackage(
    val id: String,
    @SerialName("member_id") val memberId: String,
    @SerialName("trainer_name") val trainerName: String,
    @SerialName("total_sessions") val totalSessions: Int,
    @SerialName("used_sessions") val usedSessions: Int,
    @SerialName("remaining_sessions") val remainingSessions: Int,
    val amount: Double,
    val status: String,                                   // active | completed | cancelled
    @SerialName("started_text") val startedText: String  // "14 Dec 2026"
) {
    /** 0f..1f for the progress bar. */
    val progress: Float
        get() = if (totalSessions == 0) 0f else usedSessions.toFloat() / totalSessions

    /** ₹ per session, for display only. */
    val pricePerSession: Double
        get() = if (totalSessions == 0) 0.0 else amount / totalSessions
}

/** One marked session (from the pt_session_list view). */
@Serializable
data class PtSession(
    val id: String,
    @SerialName("trainer_name") val trainerName: String,
    @SerialName("session_text") val sessionText: String,   // "14 Dec 2026, 6:30 PM"
    val notes: String? = null
)

@Serializable
private data class TrainerNameRow(@SerialName("trainer_name") val trainerName: String)

interface PtRepository {
    /** The member's active package, or null. */
    suspend fun getActivePackage(memberId: String): PtPackage?

    /** Newest first. */
    suspend fun getSessions(memberId: String, limit: Long = 50): List<PtSession>

    /** Trainer names this gym already used – shown as suggestions so spelling stays the same. */
    suspend fun getTrainerNames(gymId: String): List<String>

    suspend fun createPackage(memberId: String, trainerName: String, sessions: Int, amount: Double)

    /** Returns sessions left after adding. */
    suspend fun addSessions(packageId: String, sessions: Int, amount: Double): Int

    /** Returns sessions left after this one. Also emails the member (database trigger). */
    suspend fun markSession(packageId: String, notes: String?): Int

    suspend fun cancelPackage(packageId: String)
}

// ------------------------------------------------------------ Supabase

class SupabasePtRepository(
    private val client: SupabaseClient
) : PtRepository {

    override suspend fun getActivePackage(memberId: String): PtPackage? =
        client.from("pt_package_overview")
            .select {
                filter {
                    eq("member_id", memberId)
                    eq("status", "active")
                }
                limit(1)
            }
            .decodeList<PtPackage>()
            .firstOrNull()

    override suspend fun getSessions(memberId: String, limit: Long): List<PtSession> =
        client.from("pt_session_list")
            .select {
                filter { eq("member_id", memberId) }
                order("session_at", Order.DESCENDING)
                limit(limit)
            }
            .decodeList<PtSession>()

    override suspend fun getTrainerNames(gymId: String): List<String> =
        client.from("pt_packages")
            .select(columns = Columns.list("trainer_name")) {
                filter { eq("gym_id", gymId) }
                order("created_at", Order.DESCENDING)
                limit(200)
            }
            .decodeList<TrainerNameRow>()
            .map { it.trainerName.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }

    override suspend fun createPackage(memberId: String, trainerName: String, sessions: Int, amount: Double) {
        client.postgrest.rpc(
            "create_pt_package",
            buildJsonObject {
                put("p_member_id", memberId)
                put("p_trainer_name", trainerName.trim())
                put("p_sessions", sessions)
                put("p_amount", amount)
            }
        )
    }

    override suspend fun addSessions(packageId: String, sessions: Int, amount: Double): Int =
        client.postgrest.rpc(
            "add_pt_sessions",
            buildJsonObject {
                put("p_package_id", packageId)
                put("p_sessions", sessions)
                put("p_amount", amount)
            }
        ).decodeAs<Int>()

    override suspend fun markSession(packageId: String, notes: String?): Int =
        client.postgrest.rpc(
            "mark_pt_session",
            buildJsonObject {
                put("p_package_id", packageId)
                put("p_notes", notes?.trim()?.takeIf { it.isNotEmpty() })
            }
        ).decodeAs<Int>()

    override suspend fun cancelPackage(packageId: String) {
        client.postgrest.rpc(
            "cancel_pt_package",
            buildJsonObject { put("p_package_id", packageId) }
        )
    }
}

/** Turns the database error codes into messages the owner understands. */
fun Throwable.toPtMessage(fallback: String): String {
    val text = message.orEmpty()
    return when {
        "PT_ALREADY_ACTIVE" in text -> "This member already has an active PT package. Add sessions to it instead."
        "NO_SESSIONS_LEFT" in text -> "No sessions left in this package. Add more sessions first."
        "PACKAGE_NOT_ACTIVE" in text -> "This PT package is no longer active."
        "TRAINER_REQUIRED" in text -> "Enter the trainer's name."
        "INVALID_SESSIONS" in text -> "Enter the number of sessions."
        "INVALID_AMOUNT" in text -> "Enter a valid amount."
        else -> fallback
    }
}
