package com.djphy.gymsphere.features.renewals.data

import com.djphy.gymsphere.features.renewals.RenewalMember
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order

class SupabaseRenewalsRepository(
    private val supabase: SupabaseClient,
    private val mapper: RenewalMapper = RenewalMapper()
) : RenewalsRepository {

    override suspend fun getRenewals(): List<RenewalMember> =
        supabase.from(RENEWALS_VIEW)
            .select { order("days_left", Order.ASCENDING) }
            .decodeList<RenewalDto>()
            .map(mapper::toMember)

    private companion object {
        const val RENEWALS_VIEW = "member_renewals"
    }
}
