package com.djphy.gymsphere.features.attendance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.djphy.gymsphere.core.network.supabase
import com.djphy.gymsphere.features.attendance.data.AttendanceRepository
import com.djphy.gymsphere.features.attendance.data.CheckInResult
import com.djphy.gymsphere.features.attendance.data.SupabaseAttendanceRepository
import com.djphy.gymsphere.features.attendance.ui.AttendanceTab
import com.djphy.gymsphere.features.attendance.ui.AttendanceUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AttendanceViewModel(
    private val repository: AttendanceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AttendanceUiState())
    val uiState: StateFlow<AttendanceUiState> = _uiState.asStateFlow()

    init {
        loadAttendance()
    }

    fun onSendBulkReminderClick() {
        showMessage("Under development")
    }

    fun loadAttendance() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                // Load both lists at the same time
                val (recent, atRisk) = coroutineScope {
                    val recent = async { repository.getTodayAttendance() }
                    val atRisk = async { repository.getAtRiskMembers() }
                    recent.await() to atRisk.await()
                }
                _uiState.update {
                    it.copy(recentAttendance = recent, atRiskAttendance = atRisk, isLoading = false)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, userMessage = "Couldn't load attendance. Check your internet and try again.")
                }
            }
        }
    }

    fun onTabSelected(tab: AttendanceTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun onMemberIdInputChange(input: String) {
        _uiState.update { it.copy(memberIdInput = input) }
    }

    fun onConfirmCheckIn() = checkIn(_uiState.value.memberIdInput)

    // If the QR holds a link (e.g. https://.../members/<id>), use just the member id inside it
    fun onQrScanned(code: String) = checkIn(MEMBER_ID_REGEX.find(code)?.value ?: code)

    fun onMessageShown() {
        _uiState.update { it.copy(userMessage = null) }
    }

    private fun checkIn(identifier: String) {
        val input = identifier.trim()
        if (input.isEmpty()) {
            showMessage("Enter a member ID or phone number")
            return
        }
        if (_uiState.value.isCheckingIn) return // ignore double taps

        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingIn = true) }
            try {
                when (val result = repository.checkIn(input)) {
                    is CheckInResult.Success -> {
                        _uiState.update { it.copy(memberIdInput = "", userMessage = result.toMessage()) }
                        loadAttendance()
                    }
                    CheckInResult.MemberNotFound -> showMessage("No member found for \"$input\"")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                showMessage("Check-in failed. Please try again.")
            } finally {
                _uiState.update { it.copy(isCheckingIn = false) }
            }
        }
    }

    private fun showMessage(message: String) {
        _uiState.update { it.copy(userMessage = message) }
    }

    private fun CheckInResult.Success.toMessage(): String = when {
        alreadyCheckedIn -> "$memberName already checked in today"
        status == AttendanceStatus.Expired -> "$memberName checked in, but membership has expired"
        status == AttendanceStatus.Pending -> "$memberName checked in, membership is pending"
        else -> "$memberName checked in"
    }

    companion object {
        private val MEMBER_ID_REGEX =
            Regex("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}")

        // The only place that decides which repository is used.
        // TODO: replace SupabaseClientProvider.client with your existing Supabase client.
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                AttendanceViewModel(
                    repository = SupabaseAttendanceRepository(supabase)
                )
            }
        }
    }
}