package com.djphy.gymsphere.features.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.djphy.gymsphere.core.network.supabase
import com.djphy.gymsphere.core.session.SessionManager
import com.djphy.gymsphere.features.dashboard.data.EarningsRepository
import com.djphy.gymsphere.features.dashboard.data.SupabaseEarningsRepository
import com.djphy.gymsphere.features.members.data.repository.MemberRepository
import com.djphy.gymsphere.features.onboarding.data.repository.GymRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DashboardUiState(
    val gymName: String = "",
    val lifetimeEarnings: Double = 0.0,
    val monthlyEarnings: Double = 0.0,
    val monthLabel: String = "",            // "Dec"
    val monthlyGrowth: String? = null,      // "+12.5% vs last month", hidden when null
    val activeMembers: Int = 0,
    val expiredMembers: Int = 0,
    val connectionStatus: String = "Checking...",
    val revenueYear: Int = 0,
    val revenueByMonth: List<Double> = emptyList()   // Jan..current month
)

class DashboardViewModel(
    private val repository: MemberRepository = MemberRepository(),
    private val gymRepository: GymRepository = GymRepository(),
    private val earningsRepository: EarningsRepository = SupabaseEarningsRepository(supabase)
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        checkSupabaseConnection()
    }

    /** Called every time the dashboard opens. */
    fun refresh() {
        val gymId = SessionManager.gymId ?: return
        loadGym(gymId)
        loadEarnings(gymId)
    }

    private fun checkSupabaseConnection() {
        viewModelScope.launch {
            val isConnected = repository.testConnection()
            _uiState.update {
                it.copy(connectionStatus = if (isConnected) "Supabase Connected" else "Supabase Error")
            }
        }
    }

    /** Gym name + member counts (from the gyms row, kept up to date by your trigger). */
    private fun loadGym(gymId: String) {
        viewModelScope.launch {
            try {
                val gym = gymRepository.getGymDashboard(gymId) ?: return@launch
                _uiState.update {
                    it.copy(
                        gymName = gym.name,
                        activeMembers = gym.active_members_count,
                        expiredMembers = gym.expired_members_count
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("Dashboard gym load error: ${e.message}")
            }
        }
    }

    /** Earnings cards + revenue chart, all calculated in Supabase from the payments table. */
    private fun loadEarnings(gymId: String) {
        viewModelScope.launch {
            try {
                val earnings = earningsRepository.getEarnings(gymId)
                _uiState.update {
                    it.copy(
                        lifetimeEarnings = earnings.lifetime,
                        monthlyEarnings = earnings.thisMonth,
                        monthLabel = earnings.monthLabel,
                        monthlyGrowth = earnings.growthText,
                        revenueYear = earnings.year,
                        revenueByMonth = earnings.monthlyRevenue
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("Dashboard earnings load error: ${e.message}")
            }
        }
    }
}