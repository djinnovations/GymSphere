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
    data object ProfileUpdateSuccess : OnboardingEvent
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
    private var isInitialized = false

    private var originalPrograms: List<ProgramDto> = emptyList()

    fun initialize(isEditMode: Boolean) {
        // Don't reload when coming back from AddProgramScreen.
        if (isInitialized) return

        isInitialized = true

        if (isEditMode) {
            loadGymProfile()
        } else {
            loadDraft()
        }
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
        println("updateProgram")
        val newState = _uiState.updateAndGet { state ->
            val updatedPrograms = state.programs.map {
                if (it.id != null && it.id == program.id) program
                else if (it.id == null && it.name == program.name) program
                else it
            }
            println("updatedPrograms- $updatedPrograms")
            state.copy(programs = updatedPrograms)
        }
        saveAsDraft(newState)
    }

    fun removeProgram(program: ProgramDto) {
        // Remove immediately from UI
        _uiState.update { state ->
            state.copy(
                programs = state.programs.filter {
                    it.id != program.id
                }
            )
        }

        // If this program already exists in Supabase,
        // delete it from the database as well.
        val programId = program.id ?: return

        viewModelScope.launch {
            try {
                repository.deleteProgram(programId)
            } catch (e: Exception) {
                println("Failed to delete program: ${e.message}")
            }
        }
    }

    fun saveAsDraft(state: OnboardingUiState = _uiState.value) {
        draftManager.saveDraft(state)
    }

    fun updateProfile() {
        val state = _uiState.value

        if (state.gymName.isBlank() || state.email.isBlank()) {
            _uiState.update {
                it.copy(
                    errorMessage = "Gym Name and Email are required"
                )
            }
            return
        }

        val gymId = SessionManager.gymId

        if (gymId.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    errorMessage = "Gym session not found"
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {
                val gymDto = GymDto(
                    id = gymId,
                    name = state.gymName,
                    branch = state.branch,
                    email = state.email,
                    phone = state.phone
                )

                // 1. Update gym profile
                repository.updateGym(gymDto)

                // 2. Synchronize programs
                val programsWithGymId = state.programs.map {
                    it.copy(gym_id = gymId)
                }
                // Already in Supabase (have an id) -> update them.
                // Added just now (no id yet)     -> insert them, Supabase creates the id.
                // Sending both in one upsert fails, because new rows would send "id": null.
                val existingPrograms = programsWithGymId.filter { it.id != null }
                val newPrograms = programsWithGymId.filter { it.id == null }

                if (existingPrograms.isNotEmpty()) {
                    repository.upsertPrograms(existingPrograms)
                }
                if (newPrograms.isNotEmpty()) {
                    repository.savePrograms(newPrograms)
                }

                // 3. Re-read from Supabase so every program now has its real id
                val savedPrograms = repository.getPrograms(gymId)
                originalPrograms = savedPrograms

                // 4. Success
                _uiState.update {
                    it.copy(
                        programs = savedPrograms,
                        isLoading = false,
                        errorMessage = null
                    )
                }

                _events.emit(
                    OnboardingEvent.ProfileUpdateSuccess
                )
                resetInitialization()
            } catch (e: Exception) {
                println("Profile update failed: ${e.message}")
                e.printStackTrace()

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Couldn't save changes. Check your internet and try again."
                    )
                }
            }
        }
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

    /** Called by the screen after the snackbar has shown the message. */
    fun onErrorShown() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun clearPassword() {
        _uiState.update {
            it.copy(password = "")
        }
    }

    private fun resetInitialization() {
        isInitialized = false
    }

    private fun loadGymProfile() {
        val gymId = SessionManager.gymId
        println("gymid- $gymId")
        if (gymId.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = "Gym session not found"
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {
                println("inside try")
                val gym = repository.getGymDashboard(gymId)
                    ?: throw Exception("Gym profile not found")

                val programs = repository.getPrograms(gymId)

                originalPrograms = programs
                println("programs- $programs")
                _uiState.update { current ->
                    println("uiState.update")
                    current.copy(
                        gymName = gym.name,
                        branch = gym.branch,
                        email = gym.email,
                        phone = gym.phone,
                        programs = programs,
                        isLoading = false,
                        errorMessage = null
                    )
                }

            } catch (e: Exception) {
                e.printStackTrace()

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Failed to load gym profile"
                    )
                }
            }
        }
    }
}