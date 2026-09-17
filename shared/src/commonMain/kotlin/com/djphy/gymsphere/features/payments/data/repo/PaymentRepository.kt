package com.djphy.gymsphere.features.payments.data.repo

import com.djphy.gymsphere.core.network.supabase
import com.djphy.gymsphere.core.session.SessionManager
import com.djphy.gymsphere.features.payments.data.model.PaymentDto
import com.djphy.gymsphere.features.payments.data.model.PaymentInsertDto
import io.github.jan.supabase.postgrest.from


/*
 * Author: Dharshan SG
 * Created: 16/09/26
 */
class PaymentRepository {

    suspend fun addPayment(
        memberId: String,
        amount: Double,
        paymentType: String? = null,
        notes: String? = null
    ): PaymentDto {
        val gymId = SessionManager.gymId!!
        val payment = PaymentInsertDto(
            gym_id = gymId,
            member_id = memberId,
            amount = amount,
            payment_type = paymentType,
            notes = notes
        )

        return supabase
            .from("payments")
            .insert(payment) {
                select()
            }
            .decodeSingle()
    }
}