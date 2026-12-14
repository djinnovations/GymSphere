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
    val annualRate: String = "",
    val validationError: String? = null
) {
    /** Monthly price as a number, or null while it's empty / not a valid number. */
    val monthly: Double? get() = monthlyRate.toDoubleOrNull()?.takeIf { it > 0 }
}

class AddProgramViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AddProgramUiState())
    val uiState: StateFlow<AddProgramUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) { _uiState.update { it.copy(name = value, validationError = null) } }
    fun onDescriptionChange(value: String) { _uiState.update { it.copy(description = value) } }
    fun onMonthlyRateChange(value: String) { _uiState.update { it.copy(monthlyRate = value.onlyPrice(), validationError = null) } }
    fun onQuarterlyRateChange(value: String) { _uiState.update { it.copy(quarterlyRate = value.onlyPrice()) } }
    fun onBiAnnualRateChange(value: String) { _uiState.update { it.copy(biAnnualRate = value.onlyPrice()) } }
    fun onAnnualRateChange(value: String) { _uiState.update { it.copy(annualRate = value.onlyPrice()) } }

    fun clearState() {
        _uiState.value = AddProgramUiState()
    }

    fun setInitialProgram(program: ProgramDto) {
        _uiState.update {
            it.copy(
                id = program.id,
                name = program.name,
                description = program.description ?: "",
                monthlyRate = program.monthly_rate.asInput(),
                quarterlyRate = program.quarterly_rate?.asInput() ?: "",
                biAnnualRate = program.bi_annual_rate?.asInput() ?: "",
                annualRate = program.annual_rate?.asInput() ?: "",
                validationError = null
            )
        }
    }

    /**
     * Returns the program to save, or null (and shows a message) if something required is missing.
     * Empty 3 / 6 / 12-month prices stay empty: members then pay the full monthly price
     * for each month. The gym decides whether to give any discount.
     */
    fun getProgramDto(): ProgramDto? {
        val state = _uiState.value
        val monthly = state.monthly

        val error = when {
            state.name.isBlank() -> "Enter a program name"
            monthly == null -> "Enter the monthly price"
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(validationError = error) }
            return null
        }
        monthly!!

        return ProgramDto(
            id = state.id,
            name = state.name.trim(),
            description = state.description.trim(),
            monthly_rate = monthly,
            quarterly_rate = state.quarterlyRate.toDoubleOrNull(),
            bi_annual_rate = state.biAnnualRate.toDoubleOrNull(),
            annual_rate = state.annualRate.toDoubleOrNull()
        )
    }
}

/** 500.0 -> "500", 499.5 -> "499.5" (so the field doesn't show "500.0") */
private fun Double.asInput(): String =
    if (this % 1.0 == 0.0) toLong().toString() else toString()

/** Keeps only digits and one dot, so "1,500" or "₹1500" become "1500". */
private fun String.onlyPrice(): String {
    val cleaned = filter { it.isDigit() || it == '.' }
    val firstDot = cleaned.indexOf('.')
    return if (firstDot == -1) cleaned
    else cleaned.substring(0, firstDot + 1) + cleaned.substring(firstDot + 1).replace(".", "")
}