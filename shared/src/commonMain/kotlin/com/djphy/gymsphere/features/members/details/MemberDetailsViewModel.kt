package com.djphy.gymsphere.features.members.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.djphy.gymsphere.core.network.supabase
import com.djphy.gymsphere.core.session.SessionManager
import com.djphy.gymsphere.features.members.data.model.MemberOverviewDto
import com.djphy.gymsphere.features.members.data.repository.MemberRepository
import com.djphy.gymsphere.features.pt.data.PtPackage
import com.djphy.gymsphere.features.pt.data.PtRepository
import com.djphy.gymsphere.features.pt.data.PtSession
import com.djphy.gymsphere.features.pt.data.SupabasePtRepository
import com.djphy.gymsphere.features.pt.data.toPtMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Which bottom sheet / dialog is open on Member Details. */
sealed interface PtDialog {
    /** Confirm "session done" (+ optional note). */
    data object MarkSession : PtDialog

    /** Sell a new package (member has no active PT). */
    data object StartPackage : PtDialog

    /** Top up the active package. */
    data object AddSessions : PtDialog

    /** "Cancel PT? Remaining sessions will be lost." */
    data object Cancel : PtDialog
}

/** Fields typed into the Start / Add sessions sheets. */
data class PtInput(
    val trainerName: String = "",
    val sessions: String = "",
    val amount: String = "",
    val notes: String = ""
) {
    val sessionsCount: Int? get() = sessions.toIntOrNull()?.takeIf { it > 0 }
    val amountValue: Double? get() = amount.toDoubleOrNull()?.takeIf { it >= 0 }
}

data class MemberDetailsUiState(
    val member: MemberOverviewDto? = null,
    val activePackage: PtPackage? = null,
    val sessions: List<PtSession> = emptyList(),
    val trainerSuggestions: List<String> = emptyList(),
    val isLoading: Boolean = true,
    val loadError: String? = null,
    val dialog: PtDialog? = null,
    val input: PtInput = PtInput(),
    val isSaving: Boolean = false,
    val dialogError: String? = null,
    val userMessage: String? = null       // snackbar
)

class MemberDetailsViewModel(
    private val memberRepository: MemberRepository = MemberRepository(),
    private val ptRepository: PtRepository = SupabasePtRepository(supabase)
) : ViewModel() {

    private val _uiState = MutableStateFlow(MemberDetailsUiState())
    val uiState: StateFlow<MemberDetailsUiState> = _uiState.asStateFlow()

    private var memberId: String? = null

    /** Called when the screen opens (and after Edit / Renew, so numbers are fresh). */
    fun load(memberId: String) {
        val switchedMember = this.memberId != memberId
        this.memberId = memberId
        if (switchedMember) {
            // Don't flash the previous member's data
            _uiState.value = MemberDetailsUiState()
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = it.member == null, loadError = null) }
            try {
                coroutineScope {
                    val member = async { memberRepository.getMemberOverview(memberId) }
                    val pkg = async { ptRepository.getActivePackage(memberId) }
                    val sessions = async { ptRepository.getSessions(memberId) }
                    _uiState.update {
                        it.copy(
                            member = member.await(),
                            activePackage = pkg.await(),
                            sessions = sessions.await(),
                            isLoading = false,
                            loadError = if (member.await() == null) "Member not found" else null
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("Member details load error: ${e.message}")
                _uiState.update {
                    it.copy(isLoading = false, loadError = "Couldn't load member. Check your internet and try again.")
                }
            }
        }
        loadTrainerSuggestions()
    }

    private fun loadTrainerSuggestions() {
        val gymId = SessionManager.gymId ?: return
        viewModelScope.launch {
            try {
                val names = ptRepository.getTrainerNames(gymId)
                _uiState.update { it.copy(trainerSuggestions = names) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("Trainer names error: ${e.message}")   // optional
            }
        }
    }

    // ------------------------------------------------------------ dialogs

    fun openDialog(dialog: PtDialog) {
        val pkg = _uiState.value.activePackage
        _uiState.update {
            it.copy(
                dialog = dialog,
                dialogError = null,
                // Start: suggest the last trainer; others start empty
                input = PtInput(trainerName = if (dialog == PtDialog.StartPackage) "" else pkg?.trainerName.orEmpty())
            )
        }
    }

    fun dismissDialog() {
        if (_uiState.value.isSaving) return
        _uiState.update { it.copy(dialog = null, dialogError = null) }
    }

    fun onTrainerChange(value: String) = updateInput { it.copy(trainerName = value) }
    fun onSessionsChange(value: String) = updateInput { it.copy(sessions = value.filter { c -> c.isDigit() }.take(3)) }
    fun onAmountChange(value: String) = updateInput { it.copy(amount = value.filter { c -> c.isDigit() || c == '.' }) }
    fun onNotesChange(value: String) = updateInput { it.copy(notes = value.take(200)) }

    private fun updateInput(transform: (PtInput) -> PtInput) {
        _uiState.update { it.copy(input = transform(it.input), dialogError = null) }
    }

    // ------------------------------------------------------------ actions

    fun confirmMarkSession() {
        val pkg = _uiState.value.activePackage ?: return
        runPtAction(fallbackError = "Couldn't save the session. Check your internet and try again.") {
            val left = ptRepository.markSession(pkg.id, _uiState.value.input.notes)
            when (left) {
                0 -> "Session recorded. All PT sessions used."
                1 -> "Session recorded. 1 session left."
                else -> "Session recorded. $left sessions left."
            }
        }
    }

    fun confirmStartPackage() {
        val id = memberId ?: return
        val input = _uiState.value.input
        val error = when {
            input.trainerName.isBlank() -> "Enter the trainer's name"
            input.sessionsCount == null -> "Enter the number of sessions"
            input.amountValue == null -> "Enter the amount paid"
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(dialogError = error) }
            return
        }
        runPtAction(fallbackError = "Couldn't start PT. Check your internet and try again.") {
            ptRepository.createPackage(id, input.trainerName, input.sessionsCount!!, input.amountValue!!)
            "PT package started: ${input.sessionsCount} sessions with ${input.trainerName.trim()}"
        }
    }

    fun confirmAddSessions() {
        val pkg = _uiState.value.activePackage ?: return
        val input = _uiState.value.input
        val error = when {
            input.sessionsCount == null -> "Enter the number of sessions"
            input.amountValue == null -> "Enter the amount paid"
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(dialogError = error) }
            return
        }
        runPtAction(fallbackError = "Couldn't add sessions. Check your internet and try again.") {
            val left = ptRepository.addSessions(pkg.id, input.sessionsCount!!, input.amountValue!!)
            "${input.sessionsCount} sessions added. $left sessions left."
        }
    }

    fun confirmCancel() {
        val pkg = _uiState.value.activePackage ?: return
        runPtAction(fallbackError = "Couldn't cancel PT. Check your internet and try again.") {
            ptRepository.cancelPackage(pkg.id)
            "PT cancelled"
        }
    }

    /** Runs one PT action, closes the dialog, shows a snackbar and reloads. */
    private fun runPtAction(fallbackError: String, action: suspend () -> String) {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, dialogError = null) }
            try {
                val message = action()
                _uiState.update { it.copy(isSaving = false, dialog = null, userMessage = message) }
                memberId?.let { load(it) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("PT action error: ${e.message}")
                _uiState.update { it.copy(isSaving = false, dialogError = e.toPtMessage(fallbackError)) }
            }
        }
    }

    fun onMessageShown() {
        _uiState.update { it.copy(userMessage = null) }
    }
}
