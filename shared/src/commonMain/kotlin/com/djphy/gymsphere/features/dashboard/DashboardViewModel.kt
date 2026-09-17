package com.djphy.gymsphere.features.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.djphy.gymsphere.features.members.data.repository.MemberRepository
import com.djphy.gymsphere.features.onboarding.data.repository.GymRepository
import com.djphy.gymsphere.core.session.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MemberRenewal(
    val id: String,
    val name: String,
    val expiryText: String,
    val avatarUrl: String? = null
)

data class DashboardUiState(
    val gymName: String = "",
    val lifetimeEarnings: Double = 0.0,
    val monthlyEarnings: Double = 0.0,
    val monthlyGrowth: String = "+8.2% vs last month",
    val activeMembers: Int = 458,
    val expiredMembers: Int = 24,
    val connectionStatus: String = "Checking...",
    val urgentRenewals: List<MemberRenewal> = listOf(
        MemberRenewal("1", "Marcus Vance", "Expires Tomorrow"),
        MemberRenewal("2", "Elena Rostova", "Expires in 2 days"),
        MemberRenewal("3", "John Doe", "Expires in 3 days")
    )
)

class DashboardViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()
    private val repository = MemberRepository()
    private val gymRepository = GymRepository()

    init {
        checkSupabaseConnection()
        refresh()
    }

    fun refresh() {
        loadDashboardData()
    }

    private fun checkSupabaseConnection() {
        viewModelScope.launch {
            val isConnected = repository.testConnection()
            _uiState.value = _uiState.value.copy(
                connectionStatus = if (isConnected) "Supabase Connected" else "Supabase Error"
            )
        }
    }

    private fun loadDashboardData() {
        viewModelScope.launch {
            try {
                val gymId = SessionManager.gymId
                val gym = gymRepository.getGymDashboard(gymId!!)

                gym?.let {
                    _uiState.value = _uiState.value.copy(
                        gymName = gym.name,
                        lifetimeEarnings = gym.lifetime_earnings,
                        monthlyEarnings = gym.monthly_earnings,
                        activeMembers = gym.active_members_count,
                        expiredMembers = gym.expired_members_count,
                    )
                }
            } catch (e: Exception) {
                println("Dashboard Load Error: ${e.message}")
            }
        }
    }
}
