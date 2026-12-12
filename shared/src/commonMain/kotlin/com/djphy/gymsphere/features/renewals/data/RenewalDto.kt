package com.djphy.gymsphere.features.renewals.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** One row of the member_renewals view. */
@Serializable
data class RenewalDto(
    @SerialName("member_id") val memberId: String,
    @SerialName("name") val name: String? = null,
    @SerialName("phone") val phone: String? = null,
    @SerialName("email") val email: String? = null,
    @SerialName("plan_type") val planType: String? = null,
    @SerialName("training_type") val trainingType: String? = null,
    @SerialName("gym_name") val gymName: String? = null,
    @SerialName("days_left") val daysLeft: Int
)
