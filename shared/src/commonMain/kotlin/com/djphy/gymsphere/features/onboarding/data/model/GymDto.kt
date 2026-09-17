package com.djphy.gymsphere.features.onboarding.data.model

import kotlinx.serialization.Serializable

@Serializable
data class GymDto(
    val id: String? = null,
    val name: String,
    val branch: String,
    val email: String,
    val phone: String,
    val created_at: String? = null,
    val lifetime_earnings: Double = 0.0,
    val monthly_earnings: Double = 0.0,
    val active_members_count: Int = 0,
    val expired_members_count: Int = 0
)
