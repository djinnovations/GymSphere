package com.djphy.gymsphere.features.members.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.djphy.gymsphere.core.network.supabase
import com.djphy.gymsphere.core.session.SessionManager
import com.djphy.gymsphere.features.members.Gender
import com.djphy.gymsphere.features.members.PreferredTime
import com.djphy.gymsphere.features.members.data.model.MemberDto
import com.djphy.gymsphere.features.members.data.model.MemberUpdateDto
import com.djphy.gymsphere.features.members.data.repository.MemberRepository
import com.djphy.gymsphere.features.onboarding.data.model.ProgramDto
import com.djphy.gymsphere.features.onboarding.data.repository.GymRepository
import com.djphy.gymsphere.features.pt.data.PtPackage
import com.djphy.gymsphere.features.pt.data.PtRepository
import com.djphy.gymsphere.features.pt.data.SupabasePtRepository
import com.djphy.gymsphere.features.pt.data.toPtMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditMemberUiState(
    val isLoading: Boolean = true,
    val loadError: String? = null,

    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val age: String = "",
    val notes: String = "",
    val bloodGroup: String = "",
    val goal: String = "",
    val preferredTime: PreferredTime = PreferredTime.MORNING,
    val gender: Gender? = null,
    val weight: String = "",
    val height: String = "",
    val bodyFat: String = "",

    val programs: List<ProgramDto> = emptyList(),
    val selectedProgram: ProgramDto? = null,
    val currentDuration: String = "",          // read-only here, changed through Renew

    val activePackage: PtPackage? = null,
    val showCancelPtDialog: Boolean = false,
    val isCancellingPt: Boolean = false,

    val isSaving: Boolean = false,
    val errorMessage: String? = null           // snackbar
)

class EditMemberViewModel(
    private val memberRepository: MemberRepository = MemberRepository(),
    private val gymRepository: GymRepository = GymRepository(),
    private val ptRepository: PtRepository = SupabasePtRepository(supabase)
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditMemberUiState())
    val uiState: StateFlow<EditMemberUiState> = _uiState.asStateFlow()

    /** Fires once after a successful save -> screen goes back to Member Details. */
    private val _saved = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val saved: SharedFlow<Unit> = _saved.asSharedFlow()

    private var memberId: String? = null

    fun load(memberId: String) {
        this.memberId = memberId
        _uiState.value = EditMemberUiState()          // fresh form for this member
        val gymId = SessionManager.gymId

        viewModelScope.launch {
            try {
                val member = memberRepository.getMember(memberId)
                if (member == null) {
                    _uiState.update { it.copy(isLoading = false, loadError = "Member not found") }
                    return@launch
                }
                val programs = gymId?.let { gymRepository.getPrograms(it) }.orEmpty()
                val pkg = ptRepository.getActivePackage(memberId)
                _uiState.value = member.toFormState(programs, pkg)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("Edit member load error: ${e.message}")
                _uiState.update {
                    it.copy(isLoading = false, loadError = "Couldn't load member. Check your internet and try again.")
                }
            }
        }
    }

    // ------------------------------------------------------------ fields

    fun onNameChange(v: String) = _uiState.update { it.copy(name = v) }
    fun onEmailChange(v: String) = _uiState.update { it.copy(email = v) }
    fun onPhoneChange(v: String) = _uiState.update { it.copy(phone = v) }
    fun onAgeChange(v: String) = _uiState.update { it.copy(age = v.filter { c -> c.isDigit() }.take(3)) }
    fun onNotesChange(v: String) = _uiState.update { it.copy(notes = v) }
    fun onBloodGroupChange(v: String) = _uiState.update { it.copy(bloodGroup = v) }
    fun onGoalChange(v: String) = _uiState.update { it.copy(goal = v) }
    fun onPreferredTimeChange(v: PreferredTime) = _uiState.update { it.copy(preferredTime = v) }
    fun onGenderSelected(v: Gender) = _uiState.update { it.copy(gender = v) }
    fun onWeightChange(v: String) = _uiState.update { it.copy(weight = v.decimalOnly()) }
    fun onHeightChange(v: String) = _uiState.update { it.copy(height = v.decimalOnly()) }
    fun onBodyFatChange(v: String) = _uiState.update { it.copy(bodyFat = v.decimalOnly()) }
    fun onProgramSelected(p: ProgramDto) = _uiState.update { it.copy(selectedProgram = p) }

    fun onErrorShown() = _uiState.update { it.copy(errorMessage = null) }

    // ------------------------------------------------------------ save

    fun save() {
        val id = memberId ?: return
        val s = _uiState.value
        if (s.isSaving) return

        val error = when {
            s.name.isBlank() -> "Name is required"
            s.phone.isBlank() -> "Phone is required"
            s.gender == null -> "Select the member's gender"
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(errorMessage = error) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            try {
                memberRepository.updateMember(
                    id,
                    MemberUpdateDto(
                        name = s.name.trim(),
                        email = s.email.trim().ifBlank { null },
                        phone = s.phone.trim(),
                        age = s.age.toIntOrNull(),
                        notes = s.notes.trim().ifBlank { null },
                        blood_group = s.bloodGroup.trim().ifBlank { null },
                        goal = s.goal.trim().ifBlank { null },
                        preferred_time = s.preferredTime.name,
                        weight = s.weight.toDoubleOrNull(),
                        height = s.height.toDoubleOrNull(),
                        body_fat_percentage = s.bodyFat.toDoubleOrNull(),
                        gender = s.gender?.dbValue,
                        training_type = s.selectedProgram?.name
                    )
                )
                _uiState.update { it.copy(isSaving = false) }
                _saved.emit(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("Edit member save error: ${e.message}")
                _uiState.update {
                    it.copy(isSaving = false, errorMessage = "Couldn't save changes. Check your internet and try again.")
                }
            }
        }
    }

    // ------------------------------------------------------------ cancel PT

    fun onCancelPtClick() = _uiState.update { it.copy(showCancelPtDialog = true) }

    fun onCancelPtDismiss() {
        if (_uiState.value.isCancellingPt) return
        _uiState.update { it.copy(showCancelPtDialog = false) }
    }

    fun confirmCancelPt() {
        val pkg = _uiState.value.activePackage ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isCancellingPt = true) }
            try {
                ptRepository.cancelPackage(pkg.id)
                _uiState.update {
                    it.copy(
                        isCancellingPt = false,
                        showCancelPtDialog = false,
                        activePackage = null,
                        errorMessage = "PT cancelled"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isCancellingPt = false,
                        showCancelPtDialog = false,
                        errorMessage = e.toPtMessage("Couldn't cancel PT. Check your internet and try again.")
                    )
                }
            }
        }
    }
}

private fun MemberDto.toFormState(programs: List<ProgramDto>, pkg: PtPackage?) = EditMemberUiState(
    isLoading = false,
    name = name,
    email = email.orEmpty(),
    phone = phone,
    age = age?.takeIf { it > 0 }?.toString().orEmpty(),
    notes = notes.orEmpty(),
    bloodGroup = blood_group.orEmpty(),
    goal = goal.orEmpty(),
    preferredTime = PreferredTime.entries.firstOrNull { it.name == preferred_time } ?: PreferredTime.MORNING,
    gender = Gender.fromDb(gender),
    weight = weight?.takeIf { it > 0 }?.asInput().orEmpty(),
    height = height?.takeIf { it > 0 }?.asInput().orEmpty(),
    bodyFat = body_fat_percentage?.asInput().orEmpty(),
    programs = programs,
    selectedProgram = programs.firstOrNull { it.name.equals(training_type, ignoreCase = true) },
    currentDuration = plan_type,
    activePackage = pkg
)

/** 72.0 -> "72", 72.5 -> "72.5" */
private fun Double.asInput(): String = if (this % 1.0 == 0.0) toLong().toString() else toString()

private fun String.decimalOnly(): String = filter { it.isDigit() || it == '.' }
