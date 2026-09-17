package com.djphy.gymsphere.features.onboarding

import androidx.lifecycle.ViewModel
import com.djphy.gymsphere.features.onboarding.data.model.ProgramDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AddProgramUiState(
    val id: String? = null,
    val name: String = "",
    val description: String = "",
    val monthlyRate: String = "",
    val quarterlyRate: String = "",
    val biAnnualRate: String = "",
    val annualRate: String = ""
)

class AddProgramViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AddProgramUiState())
    val uiState: StateFlow<AddProgramUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) { _uiState.update { it.copy(name = value) } }
    fun onDescriptionChange(value: String) { _uiState.update { it.copy(description = value) } }
    fun onMonthlyRateChange(value: String) { _uiState.update { it.copy(monthlyRate = value) } }
    fun onQuarterlyRateChange(value: String) { _uiState.update { it.copy(quarterlyRate = value) } }
    fun onBiAnnualRateChange(value: String) { _uiState.update { it.copy(biAnnualRate = value) } }
    fun onAnnualRateChange(value: String) { _uiState.update { it.copy(annualRate = value) } }

    fun clearState() {
        _uiState.value = AddProgramUiState()
    }

    fun setInitialProgram(program: ProgramDto) {
        _uiState.update {
            it.copy(
                id = program.id,
                name = program.name,
                description = program.description ?: "",
                monthlyRate = program.monthly_rate.toString(),
                quarterlyRate = program.quarterly_rate?.toString() ?: "",
                biAnnualRate = program.bi_annual_rate?.toString() ?: "",
                annualRate = program.annual_rate?.toString() ?: ""
            )
        }
    }

    fun getProgramDto(): ProgramDto? {
        val state = _uiState.value
        if (state.name.isBlank() || state.monthlyRate.isBlank()) return null
        
        return ProgramDto(
            id = state.id,
            name = state.name,
            description = state.description,
            monthly_rate = state.monthlyRate.toDoubleOrNull() ?: 0.0,
            quarterly_rate = state.quarterlyRate.toDoubleOrNull(),
            bi_annual_rate = state.biAnnualRate.toDoubleOrNull(),
            annual_rate = state.annualRate.toDoubleOrNull()
        )
    }
}
