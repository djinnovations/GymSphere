package com.djphy.gymsphere.features.dashboard.data

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

data class GymEarnings(
    val lifetime: Double,
    val thisMonth: Double,
    val lastMonth: Double,
    val monthLabel: String
) {
    /** "+12.5% vs last month", or null when there is nothing to compare with. */
    val growthText: String?
        get() {
            if (lastMonth <= 0.0) return null
            val percent = kotlin.math.round((thisMonth - lastMonth) / lastMonth * 1000) / 10
            val sign = if (percent >= 0) "+" else ""
            return "$sign$percent% vs last month"
        }
}

interface EarningsRepository {
    suspend fun getEarnings(gymId: String): GymEarnings
}

class SupabaseEarningsRepository(
    private val supabase: SupabaseClient
) : EarningsRepository {

    override suspend fun getEarnings(gymId: String): GymEarnings {
        val row = supabase.from("gym_earnings")
            .select { filter { eq("gym_id", gymId) } }
            .decodeSingleOrNull<GymEarningsDto>()

        return GymEarnings(
            lifetime = row?.lifetime ?: 0.0,
            thisMonth = row?.thisMonth ?: 0.0,
            lastMonth = row?.lastMonth ?: 0.0,
            monthLabel = row?.monthLabel.orEmpty()
        )
    }
}

@Serializable
private data class GymEarningsDto(
    @SerialName("gym_id") val gymId: String,
    @SerialName("lifetime_earnings") val lifetime: Double = 0.0,
    @SerialName("this_month_earnings") val thisMonth: Double = 0.0,
    @SerialName("last_month_earnings") val lastMonth: Double = 0.0,
    @SerialName("month_label") val monthLabel: String? = null
)
