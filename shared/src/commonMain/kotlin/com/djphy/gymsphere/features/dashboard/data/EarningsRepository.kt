package com.djphy.gymsphere.features.dashboard.data

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.math.round

/** What the dashboard earnings cards + revenue chart show. */
data class Earnings(
    val lifetime: Double,
    val thisMonth: Double,
    val monthLabel: String,          // "Dec"
    val growthText: String?,         // "+12.5% vs last month", null when nothing to compare
    val year: Int,                   // 2026
    val monthlyRevenue: List<Double> // Jan..current month
)

interface EarningsRepository {
    suspend fun getEarnings(gymId: String): Earnings
}

/** Exactly what the SQL function get_dashboard_earnings returns. */
@Serializable
private data class EarningsResponse(
    val lifetime: Double,
    val this_month: Double,
    val last_month: Double,
    val year: Int,
    val current_month: Int,          // 1..12
    val monthly: List<Double>        // always 12 values, Jan..Dec
)

private val MONTH_SHORT = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun",
    "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
)

/**
 * All totals are calculated inside Supabase (SQL function get_dashboard_earnings),
 * in the Asia/Kolkata time zone. The app does no date maths, so it doesn't depend
 * on kotlinx-datetime's Clock/Instant at all, and there's no 1,000-row limit.
 */
class SupabaseEarningsRepository(
    private val client: SupabaseClient
) : EarningsRepository {

    override suspend fun getEarnings(gymId: String): Earnings {
        val response = client.postgrest
            .rpc(
                "get_dashboard_earnings",
                buildJsonObject { put("p_gym_id", gymId) }
            )
            .decodeAs<EarningsResponse>()

        return Earnings(
            lifetime = response.lifetime,
            thisMonth = response.this_month,
            monthLabel = MONTH_SHORT[response.current_month - 1],
            growthText = growthText(response.this_month, response.last_month),
            year = response.year,
            monthlyRevenue = response.monthly.take(response.current_month) // hide future months
        )
    }

    /** "+12.5% vs last month" / "-3.0% vs last month", or null if last month was 0. */
    private fun growthText(thisMonth: Double, lastMonth: Double): String? {
        if (lastMonth <= 0.0) return null
        val percent = round((thisMonth - lastMonth) / lastMonth * 1000) / 10   // 1 decimal
        val sign = if (percent >= 0) "+" else ""
        return "$sign$percent% vs last month"
    }
}