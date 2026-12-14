package com.djphy.gymsphere.features.members.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MemberDto(
    val id: String? = null,

    val gym_id: String,

    val name: String,
    val email: String? = null,
    val phone: String = "",
    val age: Int? = null,
    val notes: String? = null,
    val blood_group: String? = null,
    val goal: String? = null,
    val preferred_time: String? = null,

    val weight: Double? = null,
    val height: Double? = null,
    val body_fat_percentage: Double? = null,

    val plan_type: String = "",
    val training_type: String? = null,

    val joined_at: String? = null,
    val expiry_date: String? = null,

    val status: String = "active",

    val gender: String? = null          // "male" | "female" | "other"
)