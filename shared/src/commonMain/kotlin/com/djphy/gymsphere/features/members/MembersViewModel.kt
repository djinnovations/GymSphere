package com.djphy.gymsphere.features.members

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.djphy.gymsphere.features.members.data.model.MemberDto
import com.djphy.gymsphere.features.members.data.repository.MemberRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class MemberFilter { All, Active, AtRisk }

data class MembersUiState(
    val members: List<MemberDto> = emptyList(),
    val filteredMembers: List<MemberDto> = emptyList(),
    val isLoading: Boolean = false,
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

    init {
        loadMembers()
    }

    fun loadMembers() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val members = repository.getAllMembers()
                _uiState.value = _uiState.value.copy(
                    members = members,
                    isLoading = false,
                    totalCount = members.size,
                    activeCount = members.count { it.status == "active" },
                    atRiskCount = members.count { it.status == "expired" } // Assuming expired is at-risk for now
                )
                applyFilters()
            } catch (e: Exception) {
                println("Members Load Error: ${e.message}")
                e.printStackTrace()
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        applyFilters()
    }

    fun onFilterSelected(filter: MemberFilter) {
        _uiState.value = _uiState.value.copy(selectedFilter = filter)
        applyFilters()
    }

    private fun applyFilters() {
        val state = _uiState.value
        var filtered = state.members

        // Filter by Status
        filtered = when (state.selectedFilter) {
            MemberFilter.All -> filtered
            MemberFilter.Active -> filtered.filter { it.status == "active" }
            MemberFilter.AtRisk -> filtered.filter { it.status == "expired" }
        }

        // Filter by Search Query
        if (state.searchQuery.isNotBlank()) {
            filtered = filtered.filter {
                it.name.contains(state.searchQuery, ignoreCase = true) ||
                        it.phone.contains(state.searchQuery) ||
                (it.id?.contains(state.searchQuery, ignoreCase = true) == true)
            }
        }

        _uiState.value = _uiState.value.copy(filteredMembers = filtered)
    }
}
