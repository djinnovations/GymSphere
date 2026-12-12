package com.djphy.gymsphere.features.renewals.data

import com.djphy.gymsphere.features.renewals.RenewalMember

/** What the renewals UI needs from the backend. */
interface RenewalsRepository {
    /** Members already expired or expiring within 7 days, soonest first. */
    suspend fun getRenewals(): List<RenewalMember>
}
