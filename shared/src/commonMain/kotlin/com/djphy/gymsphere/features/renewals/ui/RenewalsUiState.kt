package com.djphy.gymsphere.features.renewals.ui

import com.djphy.gymsphere.features.renewals.RenewalMember

enum class RenewalTab {
    ExpiringSoon, Expired
}

data class RenewalsUiState(
    val expiringSoon: List<RenewalMember> = emptyList(), // today → 7 days, soonest first
    val expired: List<RenewalMember> = emptyList(),      // most recently expired first
    val selectedTab: RenewalTab = RenewalTab.ExpiringSoon,
    val isLoading: Boolean = false,
    val userMessage: String? = null
) {
    /** For the dashboard card: expiring in the next 3 days. */
    val urgent: List<RenewalMember> get() = expiringSoon.filter { it.daysLeft <= URGENT_DAYS }

    val visibleMembers: List<RenewalMember>
        get() = if (selectedTab == RenewalTab.ExpiringSoon) expiringSoon else expired

    companion object {
        const val URGENT_DAYS = 3
    }
}
