package com.djphy.gymsphere.features.payments.data.repo

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** Records a membership payment and extends the member's expiry in one step. */
interface MembershipPaymentRepository {
    suspend fun recordPayment(
        memberId: String,
        amount: Double,
        months: Int,
        paymentType: String,      // "registration" or "renewal"
        planType: String?,        // e.g. "3 Months"
        trainingType: String?     // e.g. "cardio"
    )
}

class SupabaseMembershipPaymentRepository(
    private val supabase: SupabaseClient
) : MembershipPaymentRepository {

    override suspend fun recordPayment(
        memberId: String,
        amount: Double,
        months: Int,
        paymentType: String,
        planType: String?,
        trainingType: String?
    ) {
        supabase.postgrest.rpc(
            "record_membership_payment",
            buildJsonObject {
                put("p_member_id", memberId)
                put("p_amount", amount)
                put("p_months", months)
                put("p_payment_type", paymentType)
                put("p_plan_type", planType)
                put("p_training_type", trainingType)
            }
        )
    }
}

object PaymentType {
    const val REGISTRATION = "registration"
    const val RENEWAL = "renewal"
}
