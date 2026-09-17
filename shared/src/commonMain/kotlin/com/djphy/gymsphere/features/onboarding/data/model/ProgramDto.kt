package com.djphy.gymsphere.features.onboarding.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ProgramDto(
    val id: String? = null,
    val gym_id: String? = null,
    val name: String,
    val description: String? = null,
    val monthly_rate: Double,
    val quarterly_rate: Double? = null,
    val bi_annual_rate: Double? = null,
    val annual_rate: Double? = null,
    val created_at: String? = null
)
