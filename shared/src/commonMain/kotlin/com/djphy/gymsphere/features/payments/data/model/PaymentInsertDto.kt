package com.djphy.gymsphere.features.payments.data.model

import kotlinx.serialization.Serializable

@Serializable
data class PaymentInsertDto(
    val gym_id: String,
    val member_id: String,
    val amount: Double,
    val payment_date: String? = null,
    val payment_type: String? = null,
    val notes: String? = null
)
