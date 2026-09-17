package com.djphy.gymsphere.features.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.djphy.gymsphere.core.network.AuthRepository
import com.djphy.gymsphere.core.session.DraftManager
import com.djphy.gymsphere.core.session.SessionManager
import com.djphy.gymsphere.features.onboarding.data.model.GymDto
import com.djphy.gymsphere.features.onboarding.data.model.ProgramDto
import com.djphy.gymsphere.features.onboarding.data.repository.GymRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
data class OnboardingUiState(
    val gymName: String = "",
    val branch: String = "",
    val email: String = "",
    val phone: String = "",
    val password: String = "",
    val programs: List<ProgramDto> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

sealed interface OnboardingEvent {
    data object RegistrationSuccess : OnboardingEvent
}

class OnboardingViewModel : ViewModel() {
    private val repository = GymRepository()
    private val authRepository = AuthRepository()
    private val draftManager = DraftManager()
    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()
    private val _events = MutableSharedFlow<OnboardingEvent>(
        extraBufferCapacity = 1
    )
    val events: SharedFlow<OnboardingEvent> = _events.asSharedFlow()

    init {
        loadDraft()
    }

    private fun loadDraft() {
        draftManager.getDraft()?.let { draft ->
            _uiState.update { 
                draft.copy(isLoading = false)
            }
        }
    }

    fun onGymNameChange(value: String) { 
        val newState = _uiState.updateAndGet { it.copy(gymName = value) } 
        saveAsDraft(newState)
    }
    fun onBranchChange(value: String) { 
        val newState = _uiState.updateAndGet { it.copy(branch = value) } 
        saveAsDraft(newState)
    }
    fun onEmailChange(value: String) { 
        val newState = _uiState.updateAndGet { it.copy(email = value) } 
        saveAsDraft(newState)
    }
    fun onPhoneChange(value: String) { 
        val newState = _uiState.updateAndGet { it.copy(phone = value) } 
        saveAsDraft(newState)
    }
    fun onPasswordChange(value: String) { 
        val newState = _uiState.updateAndGet { it.copy(password = value) } 
        saveAsDraft(newState)
    }

    fun addProgram(program: ProgramDto) {
        val newState = _uiState.updateAndGet { it.copy(programs = it.programs + program) }
        saveAsDraft(newState)
    }

    fun updateProgram(program: ProgramDto) {
        val newState = _uiState.updateAndGet { state ->
            val updatedPrograms = state.programs.map {
                if (it.id != null && it.id == program.id) program
                else if (it.id == null && it.name == program.name) program
                else it
            }
            state.copy(programs = updatedPrograms)
        }
        saveAsDraft(newState)
    }

    fun removeProgram(program: ProgramDto) {
        val newState = _uiState.updateAndGet { it.copy(programs = it.programs - program) }
        saveAsDraft(newState)
    }

    fun saveAsDraft(state: OnboardingUiState = _uiState.value) {
        draftManager.saveDraft(state)
    }

    fun completeSetup() {
        val state = _uiState.value
        if (state.gymName.isBlank() || state.email.isBlank() || state.password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Gym Name, Email and Password are required") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                // 1. Create Auth Account
                authRepository.signUp(state.email, state.password)
                
                // 2. Register Gym Profile
                val gymDto = GymDto(
                    name = state.gymName,
                    branch = state.branch,
                    email = state.email,
                    phone = state.phone
                )
                val registeredGym = repository.registerGym(gymDto)
                SessionManager.gymId = registeredGym.id
                
                // 3. Save Programs
                if (state.programs.isNotEmpty()) {
                    val programsWithId = state.programs.map { it.copy(gym_id = registeredGym.id) }
                    println("Saving programs: $programsWithId")
                    repository.savePrograms(programsWithId)
                }
                // 4. Clear draft
                draftManager.clearDraft()

                _uiState.update { it.copy(isLoading = false) }
                // 5. Tell UI that registration is completely finished
                _events.emit(
                    OnboardingEvent.RegistrationSuccess
                )
            } catch (e: Exception) {
                // Keep the loading indicator off so the user can retry
                println("Registration failed: ${e.message}")
                e.printStackTrace()
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message ?: "Registration failed") }
            }
        }
    }

    fun clearPassword() {
        _uiState.update {
            it.copy(password = "")
        }
    }
}
