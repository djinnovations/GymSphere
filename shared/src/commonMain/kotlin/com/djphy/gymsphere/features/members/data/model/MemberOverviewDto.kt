package com.djphy.gymsphere.features.members.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** One row of the member_overview view (status, days left, last visit and PT are worked out in Supabase). */
@Serializable
data class MemberOverviewDto(
    val id: String,
    val name: String,
    val phone: String? = null,
    val email: String? = null,
    val gender: String? = null,
    @SerialName("plan_type") val planType: String? = null,         // null = no plan
    @SerialName("training_type") val trainingType: String? = null,
    @SerialName("expiry_date_text") val expiryDateText: String? = null, // "15 Dec 2026"
    @SerialName("days_left") val daysLeft: Int? = null,             // negative = expired, null = no plan
    @SerialName("membership_status") val membershipStatus: String,  // active | expiring | expired | no_plan
    @SerialName("last_visit_text") val lastVisitText: String,       // "Today, 7:10 AM", "Never visited"
    @SerialName("days_since_visit") val daysSinceVisit: Int? = null,
    @SerialName("is_at_risk") val isAtRisk: Boolean = false,
    @SerialName("pt_trainer") val ptTrainer: String? = null,        // null = no active PT
    @SerialName("pt_remaining") val ptRemaining: Int? = null
)