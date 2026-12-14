package com.djphy.gymsphere.features.renewals.ui

import com.djphy.gymsphere.features.members.SubscriptionPlan
import com.djphy.gymsphere.features.members.priceFor
import com.djphy.gymsphere.features.onboarding.data.model.ProgramDto
import com.djphy.gymsphere.features.renewals.RenewalMember

enum class RenewalTab {
    ExpiringSoon, Expired
}

/** State of the "Renew" bottom sheet while it is open. */
data class RenewalForm(
    val member: RenewalMember,
    val plan: SubscriptionPlan,
    val programs: List<ProgramDto> = emptyList(),
    val program: ProgramDto? = null,
    val isLoadingPrograms: Boolean = true,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val amountText: String = ""               // what the owner collects (editable, starts at chart price)
) {
    /** Price from the program's pricing chart. */
    val chartPrice: Double get() = program?.priceFor(plan) ?: 0.0

    /** Amount that will be saved; null while the field isn't a valid number. */
    val amount: Double? get() = amountText.toDoubleOrNull()

    val canConfirm: Boolean get() = program != null && !isSaving && (amount ?: 0.0) > 0.0
}

data class RenewalsUiState(
    val expiringSoon: List<RenewalMember> = emptyList(), // today → 7 days, soonest first
    val expired: List<RenewalMember> = emptyList(),      // most recently expired first
    val selectedTab: RenewalTab = RenewalTab.ExpiringSoon,
    val isLoading: Boolean = false,
    val userMessage: String? = null,
    val renewalForm: RenewalForm? = null                 // null = sheet closed
) {
    /** For the dashboard card: expiring in the next 3 days. */
    val urgent: List<RenewalMember> get() = expiringSoon.filter { it.daysLeft <= URGENT_DAYS }

    val visibleMembers: List<RenewalMember>
        get() = if (selectedTab == RenewalTab.ExpiringSoon) expiringSoon else expired

    companion object {
        const val URGENT_DAYS = 3
    }
}