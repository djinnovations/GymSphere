package com.djphy.gymsphere.features.members

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.djphy.gymsphere.core.network.supabase
import com.djphy.gymsphere.core.session.SessionManager
import com.djphy.gymsphere.features.members.data.model.MemberDto
import com.djphy.gymsphere.features.members.data.model.MemberInsertDto
import com.djphy.gymsphere.features.members.data.repository.MemberRepository
import com.djphy.gymsphere.features.onboarding.data.model.ProgramDto
import com.djphy.gymsphere.features.onboarding.data.repository.GymRepository
import com.djphy.gymsphere.features.payments.data.repo.MembershipPaymentRepository
import com.djphy.gymsphere.features.payments.data.repo.PaymentType
import com.djphy.gymsphere.features.payments.data.repo.SupabaseMembershipPaymentRepository
import com.djphy.gymsphere.util.toUserMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.pow

/**
 * Membership durations. Discounts are NOT fixed here – they come from each
 * program's own prices (see discountPercentFor in PlanPricing.kt).
 * `discount` is kept only so older code that reads it still compiles; it is always null.
 */
enum class SubscriptionPlan(val label: String, val months: Int, val discount: String? = null) {
    MONTHLY("Monthly", 1),
    THREE_MONTHS("3 Months", 3),
    SIX_MONTHS("6 Months", 6),
    ANNUAL("Annual", 12)
}

enum class TrainingType(val label: String, val description: String) {
    STRENGTH("Strength Zone", "Free weights & machines"),
    CARDIO("Cardio Focus", "Treadmills, bikes, classes"),
    BOTH("All Access", "Full facility access")
}

enum class WeightUnit { KG, LBS }
enum class HeightUnit { CM, FEET }
enum class PreferredTime { MORNING, EVENING }

data class AddMemberUiState(
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val age: String = "",
    val notes: String = "",
    val weight: String = "",
    val weightUnit: WeightUnit = WeightUnit.KG,
    val height: String = "",
    val heightUnit: HeightUnit = HeightUnit.CM,
    val bodyFat: String = "",
    val bloodGroup: String = "",
    val goal: String = "",
    val preferredTime: PreferredTime = PreferredTime.MORNING,
    val bmi: String = "0.0",
    val bmiCategory: String = "Normal",
    val bmiColor: Long = 0xFF4CAF50, // Green
    val healthyWeightRange: String = "",
    val bmiAction: String = "",
    val selectedPlan: SubscriptionPlan = SubscriptionPlan.MONTHLY,
    val selectedTrainingType: TrainingType = TrainingType.STRENGTH,
    val programs: List<ProgramDto> = emptyList(),
    val isLoadingPrograms: Boolean = false,
    val selectedProgram: ProgramDto? = null,
    val calculatedCost: Double = 0.0,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null,
    // Set after the member row is saved, so a retry only re-tries the payment
    val savedMemberId: String? = null
)

class AddMemberViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AddMemberUiState())
    val uiState: StateFlow<AddMemberUiState> = _uiState.asStateFlow()
    private val repository = MemberRepository()
    private val paymentRepository: MembershipPaymentRepository = SupabaseMembershipPaymentRepository(supabase)
    private val gymRepository = GymRepository()

    /**
     * Called every time the Add Member screen opens, so programs added or edited
     * in Gym Profile show up straight away (this ViewModel lives as long as the app).
     */
    fun loadPrograms() {
        val gymId = SessionManager.gymId
        if (gymId == null) {
            _uiState.update { it.copy(errorMessage = "Gym session not found. Please log in again.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingPrograms = true) }
            try {
                val programs = gymRepository.getPrograms(gymId)
                _uiState.update { state ->
                    // Keep the owner's current choice if that program still exists
                    val stillThere = programs.firstOrNull { it.id != null && it.id == state.selectedProgram?.id }
                    state.copy(
                        programs = programs,
                        selectedProgram = stillThere ?: programs.firstOrNull(),
                        isLoadingPrograms = false
                    )
                }
                calculateCost()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("Add member – load programs error: ${e.message}")
                _uiState.update {
                    it.copy(
                        isLoadingPrograms = false,
                        errorMessage = "Couldn't load plans. Check your internet and try again."
                    )
                }
            }
        }
    }

    /** Called by the screen after the snackbar has shown the message. */
    fun onErrorShown() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun onNameChange(name: String) {
        _uiState.update { it.copy(name = name) }
    }

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email) }
    }

    fun onPhoneChange(phone: String) {
        _uiState.update { it.copy(phone = phone) }
    }

    fun onAgeChange(age: String) {
        _uiState.update { it.copy(age = age) }
    }

    fun onNotesChange(notes: String) {
        _uiState.update { it.copy(notes = notes) }
    }

    fun onWeightChange(weight: String) {
        _uiState.update { it.copy(weight = weight) }
        calculateBMI()
    }

    fun onWeightUnitChange(unit: WeightUnit) {
        _uiState.update { it.copy(weightUnit = unit) }
        calculateBMI()
    }

    fun onHeightChange(height: String) {
        _uiState.update { it.copy(height = height) }
        calculateBMI()
    }

    fun onHeightUnitChange(unit: HeightUnit) {
        _uiState.update { it.copy(heightUnit = unit) }
        calculateBMI()
    }

    fun onBodyFatChange(bodyFat: String) {
        _uiState.update { it.copy(bodyFat = bodyFat) }
    }

    fun onBloodGroupChange(bloodGroup: String) {
        _uiState.update { it.copy(bloodGroup = bloodGroup) }
    }

    fun onGoalChange(goal: String) {
        _uiState.update { it.copy(goal = goal) }
    }

    fun onPreferredTimeChange(time: PreferredTime) {
        _uiState.update { it.copy(preferredTime = time) }
    }

    fun onPlanSelected(plan: SubscriptionPlan) {
        _uiState.update { it.copy(selectedPlan = plan) }
        calculateCost()
    }

    fun onTrainingTypeSelected(program: ProgramDto) {
        _uiState.update { it.copy(selectedProgram = program) }
        calculateCost()
    }

    private fun calculateBMI() {
        val wInput = _uiState.value.weight.toDoubleOrNull() ?: return
        val hInput = _uiState.value.height.toDoubleOrNull() ?: return

        val weightInKg = if (_uiState.value.weightUnit == WeightUnit.LBS) wInput * 0.453592 else wInput
        val heightInMeters = if (_uiState.value.heightUnit == HeightUnit.FEET) hInput * 0.3048 else hInput / 100.0

        if (heightInMeters > 0) {
            val bmiValue = weightInKg / heightInMeters.pow(2.0)
            val roundedBmi = (bmiValue * 10).toInt() / 10.0

            val (category, color) = when {
                bmiValue < 18.5 -> "Underweight" to 0xFF2196F3
                bmiValue < 25.0 -> "Normal" to 0xFF4CAF50
                bmiValue < 30.0 -> "Overweight" to 0xFFFFC107
                else -> "Obesity" to 0xFFF44336
            }

            val minHealthyWeight = 18.5 * heightInMeters.pow(2.0)
            val maxHealthyWeight = 24.9 * heightInMeters.pow(2.0)

            val healthyRangeText = if (_uiState.value.weightUnit == WeightUnit.LBS) {
                "${(minHealthyWeight / 0.453592).toInt()} - ${(maxHealthyWeight / 0.453592).toInt()} lbs"
            } else {
                "${minHealthyWeight.toInt()} - ${maxHealthyWeight.toInt()} kg"
            }

            val action = when {
                bmiValue < 18.5 -> {
                    val gain = (minHealthyWeight - weightInKg)
                    val gainText = if (_uiState.value.weightUnit == WeightUnit.LBS) "${(gain / 0.453592).toInt()} lbs" else "${gain.toInt()} kg"
                    "Gain $gainText"
                }
                bmiValue > 24.9 -> {
                    val loss = (weightInKg - maxHealthyWeight)
                    val lossText = if (_uiState.value.weightUnit == WeightUnit.LBS) "${(loss / 0.453592).toInt()} lbs" else "${loss.toInt()} kg"
                    "Lose $lossText"
                }
                else -> "Maintain Weight"
            }

            _uiState.update { it.copy(
                bmi = roundedBmi.toString(),
                bmiCategory = category,
                bmiColor = color,
                healthyWeightRange = healthyRangeText,
                bmiAction = action
            ) }
        }
    }

    private fun calculateCost() {
        val selectedProgram = _uiState.value.selectedProgram
        val selectedPlan = _uiState.value.selectedPlan

        val total = selectedProgram?.priceFor(selectedPlan) ?: 0.0

        _uiState.update { it.copy(calculatedCost = total) }
    }

    fun registerMember(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.name.isBlank() || state.phone.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Name and Phone are required") }
            return
        }
        if (state.selectedProgram == null) {
            _uiState.update { it.copy(errorMessage = "Add a program in Gym Profile before registering members") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                // 1. Create member (skipped on retry if it was already saved)
                val memberId = state.savedMemberId ?: createMember(state)
                _uiState.update { it.copy(savedMemberId = memberId) }

                // 2. Save payment + set expiry date (one Supabase function)
                paymentRepository.recordPayment(
                    memberId = memberId,
                    amount = state.calculatedCost,
                    months = state.selectedPlan.months,
                    paymentType = PaymentType.REGISTRATION,
                    planType = state.selectedPlan.label,
                    trainingType = state.selectedProgram?.name
                )

                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                resetFields()
                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
                val message = if (_uiState.value.savedMemberId != null) {
                    "Member saved, but payment failed. Tap Register Member again to retry."
                } else {
                    e.toUserMessage("Failed to register member")
                }
                _uiState.update { it.copy(isLoading = false, errorMessage = message) }
            }
        }
    }

    private suspend fun createMember(state: AddMemberUiState): String {
        val memberDto = MemberInsertDto(
            gym_id = SessionManager.gymId!!,
            name = state.name,
            email = state.email,
            phone = state.phone,
            age = state.age.toIntOrNull() ?: 0,
            notes = state.notes,
            blood_group = state.bloodGroup,
            goal = state.goal,
            preferred_time = state.preferredTime.name,
            weight = state.weight.toDoubleOrNull() ?: 0.0,
            height = state.height.toDoubleOrNull() ?: 0.0,
            body_fat_percentage = state.bodyFat.toDoubleOrNull(),
            plan_type = state.selectedPlan.label,
            training_type = state.selectedProgram?.name ?: "Basic"
        )
        return repository.addMember(memberDto).id!!
    }

    /** Clears the form but keeps the loaded programs for the next member. */
    private fun resetFields() {
        _uiState.update { AddMemberUiState(programs = it.programs, selectedProgram = it.programs.firstOrNull()) }
        calculateCost()
    }
}