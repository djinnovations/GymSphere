package com.djphy.gymsphere.features.members.data.model


/*
 * Author: Dharshan SG
 * Created: 14/12/26
 */

import kotlinx.serialization.Serializable

/**
 * What Edit Member is allowed to change.
 * Duration (plan_type), expiry and payments are NOT here – those only change through Renew.
 */
@Serializable
data class MemberUpdateDto(
    val name: String,
    val email: String? = null,
    val phone: String? = null,
    val age: Int? = null,
    val notes: String? = null,
    val blood_group: String? = null,
    val goal: String? = null,
    val preferred_time: String? = null,
    val weight: Double? = null,
    val height: Double? = null,
    val body_fat_percentage: Double? = null,
    val gender: String? = null,
    val training_type: String? = null    // the program, e.g. "Yoga and Zumba"
)