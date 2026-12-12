package com.djphy.gymsphere.features.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.djphy.gymsphere.core.network.supabase
import com.djphy.gymsphere.core.session.SessionManager
import com.djphy.gymsphere.features.renewals.data.RenewalsRepository
import com.djphy.gymsphere.features.renewals.data.SupabaseRenewalsRepository
import com.djphy.gymsphere.features.reports.data.GymReport
import com.djphy.gymsphere.features.reports.data.ReportPeriod
import com.djphy.gymsphere.features.reports.data.ReportsRepository
import com.djphy.gymsphere.features.reports.data.SupabaseReportsRepository
import com.djphy.gymsphere.features.reports.export.CsvExport
import com.djphy.gymsphere.features.reports.export.buildPaymentsCsv
import com.djphy.gymsphere.features.reports.export.csvFileName
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReportsUiState(
    val period: ReportPeriod = ReportPeriod.Last30Days,
    val report: GymReport? = null,
    val pendingRenewals: Int? = null,      // null = not loaded yet
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val showAllPayments: Boolean = false,
    val isExporting: Boolean = false,
    val pendingExport: CsvExport? = null,  // set when a CSV is ready; the screen opens the share sheet
    val userMessage: String? = null        // shown in a snackbar
)

class ReportsViewModel(
    private val reportsRepository: ReportsRepository,
    private val renewalsRepository: RenewalsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportsUiState())
    val uiState: StateFlow<ReportsUiState> = _uiState.asStateFlow()

    private var reportJob: Job? = null

    /** Called every time the Reports tab opens (and by Retry). */
    fun load() {
        loadReport()
        loadPendingRenewals()
    }

    fun onPeriodSelected(period: ReportPeriod) {
        if (period == _uiState.value.period) return
        _uiState.update { it.copy(period = period, showAllPayments = false) }
        loadReport()
    }

    fun onToggleShowAllPayments() {
        _uiState.update { it.copy(showAllPayments = !it.showAllPayments) }
    }

    // ------------------------------------------------------------ export

    fun onExportClick() {
        if (_uiState.value.isExporting) return
        val gymId = SessionManager.gymId ?: return
        val period = _uiState.value.period

        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true) }
            try {
                val rows = reportsRepository.getPaymentsForExport(gymId, period)
                if (rows.isEmpty()) {
                    _uiState.update {
                        it.copy(isExporting = false, userMessage = "No payments in ${period.label.lowercase()} to export")
                    }
                } else {
                    val export = CsvExport(fileName = csvFileName(period), content = buildPaymentsCsv(rows))
                    _uiState.update { it.copy(isExporting = false, pendingExport = export) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("Reports export error: ${e.message}")
                _uiState.update {
                    it.copy(isExporting = false, userMessage = "Export failed. Check your internet and try again.")
                }
            }
        }
    }

    /** Called by the screen once the share sheet has been opened (or failed). */
    fun onExportHandled() {
        _uiState.update { it.copy(pendingExport = null) }
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(userMessage = message) }
    }

    fun onMessageShown() {
        _uiState.update { it.copy(userMessage = null) }
    }

    // ------------------------------------------------------------ loading

    private fun loadReport() {
        val gymId = SessionManager.gymId ?: return
        val period = _uiState.value.period

        // If the owner switches period quickly, drop the older request
        reportJob?.cancel()
        reportJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val report = reportsRepository.getReport(gymId, period)
                _uiState.update { it.copy(report = report, isLoading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("Reports load error: ${e.message}")
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Couldn't load reports. Check your internet and try again."
                    )
                }
            }
        }
    }

    /** Same source as the Renewals tab, so the numbers always match. */
    private fun loadPendingRenewals() {
        viewModelScope.launch {
            try {
                val count = renewalsRepository.getRenewals().size
                _uiState.update { it.copy(pendingRenewals = count) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("Reports renewals load error: ${e.message}")
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ReportsViewModel(
                    reportsRepository = SupabaseReportsRepository(supabase),
                    renewalsRepository = SupabaseRenewalsRepository(supabase)
                )
            }
        }
    }
}