package com.djphy.gymsphere.features.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.djphy.gymsphere.AuthUiState
import com.djphy.gymsphere.core.network.AuthRepository
import com.djphy.gymsphere.core.session.SessionManager
import com.djphy.gymsphere.features.onboarding.data.repository.GymRepository
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


/*
 * Author: Dharshan SG
 * Created: 16/09/26
 */
class AuthViewModel : ViewModel() {

    private val authRepository = AuthRepository()
    private val gymRepository = GymRepository()

    private val _uiState = MutableStateFlow<AuthUiState>(
        AuthUiState.Loading
    )

    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private var hasResolvedInitialAuth = false

    init {
        observeAuthState()
    }

    private fun observeAuthState() {
        viewModelScope.launch {
            delay(1500)

            authRepository.sessionStatus.collect { status ->
                when (status) {

                    is SessionStatus.Initializing -> {
                        if (!hasResolvedInitialAuth) {
                            _uiState.value = AuthUiState.Loading
                        }
                    }

                    is SessionStatus.Authenticated -> {
                        hasResolvedInitialAuth = true

                        try {
                            restoreGymSession()

                            _uiState.value =
                                AuthUiState.Authenticated

                        } catch (e: Exception) {
                            e.printStackTrace()

                            _uiState.value =
                                AuthUiState.Error(
                                    e.message ?: "Failed to load gym profile"
                                )
                        }
                    }

                    is SessionStatus.NotAuthenticated -> {
                        hasResolvedInitialAuth = true

                        SessionManager.gymId = null

                        _uiState.value =
                            AuthUiState.NotAuthenticated
                    }

                    is SessionStatus.RefreshFailure -> {
                        if (!hasResolvedInitialAuth) {
                            _uiState.value =
                                AuthUiState.Error(
                                    status.toString()
                                )
                        }
                    }
                }
            }
        }
    }

    private suspend fun restoreGymSession() {
        if (!SessionManager.gymId.isNullOrBlank()) {
            return
        }

        val email = authRepository.getCurrentUser()?.email
            ?: throw Exception("Authenticated user email not found")

        val gym = gymRepository.findGymByEmail(email)
            ?: throw Exception("Gym profile not found")

        SessionManager.gymId = gym.id
    }
}