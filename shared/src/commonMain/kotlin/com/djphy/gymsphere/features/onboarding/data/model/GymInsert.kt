package com.djphy.gymsphere.features.onboarding.data.model

import kotlinx.serialization.Serializable


/*
 * Author: Dharshan SG
 * Created: 16/09/26
 */
@Serializable
data class GymInsertDto(
    val name: String,
    val branch: String = "",
    val email: String,
    val phone: String = ""
)