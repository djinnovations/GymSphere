package com.djphy.gymsphere.features.members

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.djphy.gymsphere.features.members.data.model.MemberOverviewDto
import com.djphy.gymsphere.features.members.data.repository.MemberRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MemberFilter { All, Active, AtRisk }

/** Membership state worked out from the expiry date (not the stale status column). */
enum class MembershipStatus(val label: String) {
    ACTIVE("Active"),
    EXPIRING("Expiring"),
    EXPIRED("Expired"),
    NO_PLAN("No plan");

    companion object {
        fun from(value: String): MembershipStatus = when (value) {
            "active" -> ACTIVE
            "expiring" -> EXPIRING
            "expired" -> EXPIRED
            else -> NO_PLAN
        }
    }
}

val MemberOverviewDto.status: MembershipStatus
    get() = MembershipStatus.from(membershipStatus)

/** "Expires in 3 days", "Expired yesterday", "Valid till 12 Mar 2027", "No active plan" */
val MemberOverviewDto.expiryText: String
    get() {
        val days = daysLeft ?: return "No active plan"
        return when {
            days < -1 -> "Expired ${-days} days ago"
            days == -1 -> "Expired yesterday"
            days == 0 -> "Expires today"
            days == 1 -> "Expires tomorrow"
            days <= 30 -> "Expires in $days days"
            else -> "Valid till ${expiryDateText ?: ""}"
        }
    }

data class MembersUiState(
    val members: List<MemberOverviewDto> = emptyList(),
    val filteredMembers: List<MemberOverviewDto> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val searchQuery: String = "",
    val selectedFilter: MemberFilter = MemberFilter.All,
    val totalCount: Int = 0,
    val activeCount: Int = 0,
    val atRiskCount: Int = 0
)

class MembersViewModel : ViewModel() {
    private val repository = MemberRepository()
    private val _uiState = MutableStateFlow(MembersUiState())
    val uiState: StateFlow<MembersUiState> = _uiState.asStateFlow()

    /** Called every time the Members tab opens, so new members / renewals show up. */
    fun loadMembers() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = it.members.isEmpty(), errorMessage = null) }
            try {
                val members = repository.getMemberOverview()
                _uiState.update {
                    it.copy(
                        members = members,
                        isLoading = false,
                        totalCount = members.size,
                        activeCount = members.count { m -> m.status == MembershipStatus.ACTIVE || m.status == MembershipStatus.EXPIRING },
                        atRiskCount = members.count { m -> m.isAtRisk }
                    )
                }
                applyFilters()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("Members Load Error: ${e.message}")
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Couldn't load members. Check your internet and try again.")
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        applyFilters()
    }

    fun onFilterSelected(filter: MemberFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
        applyFilters()
    }

    private fun applyFilters() {
        val state = _uiState.value

        var filtered = when (state.selectedFilter) {
            MemberFilter.All -> state.members
            MemberFilter.Active -> state.members.filter {
                it.status == MembershipStatus.ACTIVE || it.status == MembershipStatus.EXPIRING
            }
            MemberFilter.AtRisk -> state.members.filter { it.isAtRisk }
        }

        val query = state.searchQuery.trim()
        if (query.isNotEmpty()) {
            // Compare digits only, so "98765 43210", "+91 98765..." and "9876543210" all match
            val queryDigits = query.filter { it.isDigit() }
            filtered = filtered.filter { member ->
                member.name.contains(query, ignoreCase = true) ||
                        (queryDigits.length >= 3 &&
                                member.phone.orEmpty().filter { it.isDigit() }.contains(queryDigits))
            }
        }

        _uiState.update { it.copy(filteredMembers = filtered) }
    }
}