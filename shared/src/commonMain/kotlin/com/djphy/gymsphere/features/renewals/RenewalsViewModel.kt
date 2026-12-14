package com.djphy.gymsphere.features.renewals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.djphy.gymsphere.core.network.supabase
import com.djphy.gymsphere.core.session.SessionManager
import com.djphy.gymsphere.features.members.SubscriptionPlan
import com.djphy.gymsphere.features.members.asAmountInput
import com.djphy.gymsphere.features.members.onlyAmount
import com.djphy.gymsphere.features.members.subscriptionPlanFromLabel
import com.djphy.gymsphere.features.onboarding.data.model.ProgramDto
import com.djphy.gymsphere.features.onboarding.data.repository.GymRepository
import com.djphy.gymsphere.features.payments.data.repo.MembershipPaymentRepository
import com.djphy.gymsphere.features.payments.data.repo.PaymentType
import com.djphy.gymsphere.features.payments.data.repo.SupabaseMembershipPaymentRepository
import com.djphy.gymsphere.features.renewals.data.RenewalsRepository
import com.djphy.gymsphere.features.renewals.data.SupabaseRenewalsRepository
import com.djphy.gymsphere.features.renewals.ui.RenewalForm
import com.djphy.gymsphere.features.renewals.ui.RenewalTab
import com.djphy.gymsphere.features.renewals.ui.RenewalsUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RenewalsViewModel(
    private val repository: RenewalsRepository,
    private val paymentRepository: MembershipPaymentRepository,
    private val gymRepository: GymRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RenewalsUiState())
    val uiState: StateFlow<RenewalsUiState> = _uiState.asStateFlow()

    // ---------------------------------------------------------------- list

    /** Called every time the Dashboard or Renewals screen opens. */
    fun loadRenewals() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val all = repository.getRenewals()
                _uiState.update { state ->
                    state.copy(
                        expiringSoon = all.filter { !it.isExpired },
                        expired = all.filter { it.isExpired }.sortedByDescending { it.daysLeft },
                        isLoading = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, userMessage = "Couldn't load renewals. Check your internet and try again.")
                }
            }
        }
    }

    fun onTabSelected(tab: RenewalTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(userMessage = message) }
    }

    fun onMessageShown() {
        _uiState.update { it.copy(userMessage = null) }
    }

    // ---------------------------------------------------------- renew sheet

    fun onRenewClick(member: RenewalMember) {
        _uiState.update {
            it.copy(renewalForm = RenewalForm(
                member = member,
                plan = subscriptionPlanFromLabel(member.planType)
            )
            )
        }
        viewModelScope.launch {
            try {
                val programs = loadPrograms()
                updateForm { form ->
                    form.copy(
                        programs = programs,
                        // pre-select the member's current program, else the first one
                        program = programs.firstOrNull { it.name.equals(member.trainingType, ignoreCase = true) }
                            ?: programs.firstOrNull(),
                        isLoadingPrograms = false
                    ).withChartAmount()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                updateForm { it.copy(isLoadingPrograms = false, errorMessage = "Couldn't load plans. Try again.") }
            }
        }
    }

    fun onRenewPlanSelected(plan: SubscriptionPlan) = updateForm { it.copy(plan = plan).withChartAmount() }

    fun onRenewProgramSelected(program: ProgramDto) = updateForm { it.copy(program = program).withChartAmount() }

    /** Owner typed a different (bargained) amount. */
    fun onRenewAmountChange(value: String) = updateForm { it.copy(amountText = value.onlyAmount(), errorMessage = null) }

    /** New plan / program -> the amount field starts again from the chart price. */
    private fun RenewalForm.withChartAmount() = copy(amountText = chartPrice.asAmountInput())

    fun onRenewDismiss() {
        if (_uiState.value.renewalForm?.isSaving == true) return // don't close mid-save
        _uiState.update { it.copy(renewalForm = null) }
    }

    fun onConfirmRenew() {
        val form = _uiState.value.renewalForm ?: return
        val program = form.program ?: return
        if (form.isSaving) return
        val amount = form.amount
        if (amount == null || amount <= 0.0) {
            updateForm { it.copy(errorMessage = "Enter the amount collected (more than ₹0)") }
            return
        }

        viewModelScope.launch {
            updateForm { it.copy(isSaving = true, errorMessage = null) }
            try {
                paymentRepository.recordPayment(
                    memberId = form.member.id,
                    amount = amount,                 // what the owner typed
                    months = form.plan.months,
                    paymentType = PaymentType.RENEWAL,
                    planType = form.plan.label,
                    trainingType = program.name
                )
                _uiState.update {
                    it.copy(
                        renewalForm = null,
                        userMessage = "${form.member.name} renewed for ${form.plan.label}"
                    )
                }
                loadRenewals()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                updateForm { it.copy(isSaving = false, errorMessage = "Renewal failed. Check your internet and try again.") }
            }
        }
    }

    private suspend fun loadPrograms(): List<ProgramDto> {
        val gymId = SessionManager.gymId ?: return emptyList()
        return gymRepository.getPrograms(gymId)
    }

    private fun updateForm(transform: (RenewalForm) -> RenewalForm) {
        _uiState.update { state ->
            state.renewalForm?.let { state.copy(renewalForm = transform(it)) } ?: state
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                RenewalsViewModel(
                    repository = SupabaseRenewalsRepository(supabase),
                    paymentRepository = SupabaseMembershipPaymentRepository(supabase),
                    gymRepository = GymRepository()
                )
            }
        }
    }
}