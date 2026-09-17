package com.djphy.gymsphere.features.onboarding.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ProgramInsertDto(
    val gym_id: String,
    val name: String,
    val description: String? = null,
    val monthly_rate: Double? = null,
    val quarterly_rate: Double? = null,
    val bi_annual_rate: Double? = null,
    val annual_rate: Double? = null
)
