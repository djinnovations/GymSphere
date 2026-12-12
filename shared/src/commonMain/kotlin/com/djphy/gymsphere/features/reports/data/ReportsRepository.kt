package com.djphy.gymsphere.features.reports.data

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

// ------------------------------------------------------------------ models

/** Options in the period dropdown. [key] is what the SQL function expects. */
enum class ReportPeriod(val key: String, val label: String) {
    Last7Days("7d", "Last 7 Days"),
    Last30Days("30d", "Last 30 Days"),
    Last90Days("90d", "Last 90 Days"),
    ThisYear("year", "This Year")
}

data class GymReport(
    val collections: Double,
    val previousCollections: Double,
    val activeMembers: Int,
    val newMembers: Int,
    val growth: List<GrowthPoint>,        // last 6 months, oldest first
    val split: List<PlanSplit>,           // biggest first
    val recentPayments: List<RecentPayment>
) {
    /** % change vs the previous period of the same length; null when there's nothing to compare. */
    val collectionsChangePercent: Double?
        get() = if (previousCollections > 0) {
            (collections - previousCollections) / previousCollections * 100
        } else null
}

data class GrowthPoint(val monthLabel: String, val totalMembers: Int)

data class PlanSplit(val planName: String, val amount: Double)

data class RecentPayment(
    val id: String,
    val memberName: String,
    val planType: String?,
    val amount: Double,
    val paymentType: String?,   // "new", "renewal"
    val dateText: String        // "12 Dec 2026"
)

/** One row of the exported CSV. */
data class ExportPayment(
    val date: String,           // "13-12-2026"
    val time: String,           // "07:45 PM"
    val memberName: String,
    val phone: String?,
    val planType: String?,
    val paymentType: String?,
    val amount: Double,
    val notes: String?
)

interface ReportsRepository {
    suspend fun getReport(gymId: String, period: ReportPeriod): GymReport

    /** Every payment in the period, newest first. */
    suspend fun getPaymentsForExport(gymId: String, period: ReportPeriod): List<ExportPayment>
}

// ---------------------------------------------- what Supabase sends back

@Serializable
private data class ReportResponse(
    val collections: Double,
    @SerialName("prev_collections") val prevCollections: Double,
    @SerialName("active_members") val activeMembers: Int,
    @SerialName("new_members") val newMembers: Int,
    val growth: List<GrowthDto> = emptyList(),
    val split: List<SplitDto> = emptyList(),
    val recent: List<RecentDto> = emptyList()
)

@Serializable
private data class GrowthDto(val month: String, val total: Int)

@Serializable
private data class SplitDto(val plan: String, val amount: Double)

@Serializable
private data class RecentDto(
    val id: String,
    @SerialName("member_name") val memberName: String,
    @SerialName("plan_type") val planType: String? = null,
    val amount: Double,
    @SerialName("payment_type") val paymentType: String? = null,
    @SerialName("date_text") val dateText: String
)

@Serializable
private data class ExportDto(
    val date: String,
    val time: String,
    @SerialName("member_name") val memberName: String,
    val phone: String? = null,
    @SerialName("plan_type") val planType: String? = null,
    @SerialName("payment_type") val paymentType: String? = null,
    val amount: Double,
    val notes: String? = null
)

// ------------------------------------------------------------ Supabase

/** Calls the SQL function get_reports – all totals are calculated in the database. */
class SupabaseReportsRepository(
    private val client: SupabaseClient
) : ReportsRepository {

    override suspend fun getReport(gymId: String, period: ReportPeriod): GymReport {
        val response = client.postgrest
            .rpc(
                "get_reports",
                buildJsonObject {
                    put("p_gym_id", gymId)
                    put("p_period", period.key)
                }
            )
            .decodeAs<ReportResponse>()

        return GymReport(
            collections = response.collections,
            previousCollections = response.prevCollections,
            activeMembers = response.activeMembers,
            newMembers = response.newMembers,
            growth = response.growth.map { GrowthPoint(it.month, it.total) },
            split = response.split.map { PlanSplit(it.plan, it.amount) },
            recentPayments = response.recent.map {
                RecentPayment(
                    id = it.id,
                    memberName = it.memberName,
                    planType = it.planType,
                    amount = it.amount,
                    paymentType = it.paymentType,
                    dateText = it.dateText
                )
            }
        )
    }

    override suspend fun getPaymentsForExport(gymId: String, period: ReportPeriod): List<ExportPayment> =
        client.postgrest
            .rpc(
                "get_payments_export",
                buildJsonObject {
                    put("p_gym_id", gymId)
                    put("p_period", period.key)
                }
            )
            .decodeAs<List<ExportDto>>()
            .map {
                ExportPayment(
                    date = it.date,
                    time = it.time,
                    memberName = it.memberName,
                    phone = it.phone,
                    planType = it.planType,
                    paymentType = it.paymentType,
                    amount = it.amount,
                    notes = it.notes
                )
            }
}