package com.djphy.gymsphere.features.renewals.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.djphy.gymsphere.core.network.supabase
import com.djphy.gymsphere.features.renewals.data.RenewalsRepository
import com.djphy.gymsphere.features.renewals.data.SupabaseRenewalsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RenewalsViewModel(
    private val repository: RenewalsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RenewalsUiState())
    val uiState: StateFlow<RenewalsUiState> = _uiState.asStateFlow()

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

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                RenewalsViewModel(SupabaseRenewalsRepository(supabase))
            }
        }
    }
}
