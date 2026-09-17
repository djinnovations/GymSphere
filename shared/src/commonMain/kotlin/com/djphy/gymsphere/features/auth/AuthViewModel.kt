package com.djphy.gymsphere.features.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.djphy.gymsphere.AuthUiState
import com.djphy.gymsphere.core.network.AuthRepository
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
                        // Only show splash during the very first initialization.
                        if (!hasResolvedInitialAuth) {
                            _uiState.value = AuthUiState.Loading
                        }
                    }

                    is SessionStatus.Authenticated -> {
                        hasResolvedInitialAuth = true
                        _uiState.value = AuthUiState.Authenticated
                    }

                    is SessionStatus.NotAuthenticated -> {
                        hasResolvedInitialAuth = true
                        _uiState.value = AuthUiState.NotAuthenticated
                    }

                    is SessionStatus.RefreshFailure -> {
                        // Depending on your desired UX,
                        // you can keep the user authenticated if
                        // an existing session couldn't be refreshed.
                        if (!hasResolvedInitialAuth) {
                            _uiState.value = AuthUiState.Error(
                                status.toString()
                            )
                        }
                    }
                }
            }
        }
    }
}