package com.djphy.gymsphere.features.members.details

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.djphy.gymsphere.core.designsystem.GymSphereButton
import com.djphy.gymsphere.core.designsystem.GymSphereCard
import com.djphy.gymsphere.features.dashboard.ui.formatIndianCurrency
import com.djphy.gymsphere.features.members.Gender
import com.djphy.gymsphere.features.members.MembershipStatus
import com.djphy.gymsphere.features.members.data.model.MemberOverviewDto
import com.djphy.gymsphere.features.members.expiryText
import com.djphy.gymsphere.features.members.status
import com.djphy.gymsphere.features.members.ui.ModernTextField
import com.djphy.gymsphere.features.members.ui.StatusBadge
import com.djphy.gymsphere.features.pt.data.PtPackage
import com.djphy.gymsphere.features.pt.data.PtSession
import com.djphy.gymsphere.features.pt.ui.PtPackageFields
import com.djphy.gymsphere.features.renewals.RenewalMember
import com.djphy.gymsphere.features.renewals.RenewalsViewModel
import com.djphy.gymsphere.features.renewals.ui.components.RenewSheet

private val PtOrange = Color(0xFFE65100)
private val PtOrangeLight = Color(0xFFFFF3E0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberDetailsScreen(
    memberId: String,
    onBack: () -> Unit,
    onEditClick: (memberId: String) -> Unit,
    viewModel: MemberDetailsViewModel = viewModel(),
    renewalsViewModel: RenewalsViewModel = viewModel(factory = RenewalsViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val renewalsState by renewalsViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Fresh data every time the screen opens (also after coming back from Edit)
    LaunchedEffect(memberId) { viewModel.load(memberId) }

    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onMessageShown()
        }
    }

    // Renew finished (or failed to load) -> show its message and refresh this screen
    LaunchedEffect(renewalsState.userMessage) {
        renewalsState.userMessage?.let {
            snackbarHostState.showSnackbar(it)
            renewalsViewModel.onMessageShown()
            viewModel.load(memberId)
        }
    }

    Scaffold(
        // This screen draws behind the phone's navigation bar (no bottom bar here),
        // so lift the snackbar above it
        snackbarHost = { SnackbarHost(snackbarHostState, modifier = Modifier.navigationBarsPadding()) },
        topBar = {
            TopAppBar(
                title = { Text("Member Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (uiState.member != null) {
                        IconButton(onClick = { onEditClick(memberId) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit member")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                windowInsets = WindowInsets.statusBars
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        val member = uiState.member
        when {
            uiState.isLoading && member == null -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            member == null -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(uiState.loadError ?: "Member not found", color = Color.Gray, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { viewModel.load(memberId) }) { Text("Retry") }
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Spacer(Modifier.height(4.dp))
                    MemberHeaderCard(member)
                    MembershipCard(
                        member = member,
                        onRenewClick = { renewalsViewModel.onRenewClick(member.toRenewalMember()) },
                        onEditClick = { onEditClick(memberId) }
                    )
                    PtCard(
                        pkg = uiState.activePackage,
                        onMarkSession = { viewModel.openDialog(PtDialog.MarkSession) },
                        onStart = { viewModel.openDialog(PtDialog.StartPackage) },
                        onAddSessions = { viewModel.openDialog(PtDialog.AddSessions) },
                        onCancel = { viewModel.openDialog(PtDialog.Cancel) }
                    )
                    SessionHistoryCard(uiState.sessions)
                    // Room at the end so the last card scrolls clear of the navigation bar
                    Spacer(Modifier.navigationBarsPadding().height(24.dp))
                }
            }
        }
    }

    // ---------------- PT dialogs
    val member = uiState.member
    when (uiState.dialog) {
        PtDialog.MarkSession -> PtSheet(
            title = "Mark PT session",
            subtitle = "${member?.name.orEmpty()} with ${uiState.activePackage?.trainerName.orEmpty()} · now",
            confirmLabel = "Confirm session",
            isSaving = uiState.isSaving,
            error = uiState.dialogError,
            onConfirm = viewModel::confirmMarkSession,
            onDismiss = viewModel::dismissDialog
        ) {
            ModernTextField(
                value = uiState.input.notes,
                onValueChange = viewModel::onNotesChange,
                label = "Note (optional)",
                placeholder = "e.g. Leg day, increased squat to 60 kg",
                minLines = 2
            )
            if (!member?.email.isNullOrBlank()) {
                Text(
                    "The member will get an email with the sessions left.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
            }
        }

        PtDialog.StartPackage -> PtSheet(
            title = "Start PT package",
            subtitle = member?.name.orEmpty(),
            confirmLabel = "Payment received - Start PT",
            isSaving = uiState.isSaving,
            error = uiState.dialogError,
            onConfirm = viewModel::confirmStartPackage,
            onDismiss = viewModel::dismissDialog
        ) {
            PtPackageFields(
                trainerName = uiState.input.trainerName,
                sessions = uiState.input.sessions,
                amount = uiState.input.amount,
                trainerSuggestions = uiState.trainerSuggestions,
                onTrainerChange = viewModel::onTrainerChange,
                onSessionsChange = viewModel::onSessionsChange,
                onAmountChange = viewModel::onAmountChange
            )
        }

        PtDialog.AddSessions -> PtSheet(
            title = "Add more sessions",
            subtitle = "With ${uiState.activePackage?.trainerName.orEmpty()} · " +
                    "${uiState.activePackage?.remainingSessions ?: 0} left now",
            confirmLabel = "Payment received - Add sessions",
            isSaving = uiState.isSaving,
            error = uiState.dialogError,
            onConfirm = viewModel::confirmAddSessions,
            onDismiss = viewModel::dismissDialog
        ) {
            PtPackageFields(
                trainerName = uiState.input.trainerName,
                sessions = uiState.input.sessions,
                amount = uiState.input.amount,
                trainerSuggestions = emptyList(),
                onTrainerChange = viewModel::onTrainerChange,
                onSessionsChange = viewModel::onSessionsChange,
                onAmountChange = viewModel::onAmountChange,
                showTrainer = false,
                amountLabel = "Amount paid now (₹)"
            )
        }

        PtDialog.Cancel -> {
            val left = uiState.activePackage?.remainingSessions ?: 0
            AlertDialog(
                onDismissRequest = viewModel::dismissDialog,
                title = { Text("Cancel PT?") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            if (left > 0) "$left unused session${if (left == 1) "" else "s"} will be lost. " +
                                    "No refund is recorded – the amount already paid stays in your revenue."
                            else "This PT package will be closed."
                        )
                        uiState.dialogError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    }
                },
                confirmButton = {
                    TextButton(onClick = viewModel::confirmCancel, enabled = !uiState.isSaving) {
                        Text("Cancel PT", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = viewModel::dismissDialog, enabled = !uiState.isSaving) {
                        Text("Keep PT")
                    }
                }
            )
        }

        null -> Unit
    }

    // ---------------- Renew (same sheet as the Renewals tab)
    renewalsState.renewalForm?.let { form ->
        RenewSheet(
            form = form,
            onPlanSelected = renewalsViewModel::onRenewPlanSelected,
            onProgramSelected = renewalsViewModel::onRenewProgramSelected,
            onAmountChange = renewalsViewModel::onRenewAmountChange,
            onConfirm = renewalsViewModel::onConfirmRenew,
            onDismiss = renewalsViewModel::onRenewDismiss
        )
    }
}

// ------------------------------------------------------------------ cards

@Composable
private fun MemberHeaderCard(member: MemberOverviewDto) {
    GymSphereCard(modifier = Modifier.fillMaxWidth(), containerColor = Color.White) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(56.dp).clip(CircleShape).background(Color(0xFFE8EAF6)),
                contentAlignment = Alignment.Center
            ) {
                Text(initialsOf(member.name), fontWeight = FontWeight.Bold, color = Color(0xFF3F51B5))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    member.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.Gray)
                    Spacer(Modifier.width(4.dp))
                    Text(member.phone?.takeIf { it.isNotBlank() } ?: "No phone", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
                Gender.fromDb(member.gender)?.let {
                    Text(it.label, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            }
            StatusBadge(member.status)
        }
    }
}

@Composable
private fun MembershipCard(
    member: MemberOverviewDto,
    onRenewClick: () -> Unit,
    onEditClick: () -> Unit
) {
    GymSphereCard(modifier = Modifier.fillMaxWidth(), containerColor = Color.White) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Membership", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            InfoRow("Duration", member.planType ?: "No plan")
            InfoRow("Program", member.trainingType ?: "—")
            InfoRow(
                "Validity",
                member.expiryText,
                valueColor = when (member.status) {
                    MembershipStatus.EXPIRED -> Color(0xFFD32F2F)
                    MembershipStatus.EXPIRING -> PtOrange
                    else -> MaterialTheme.colorScheme.onSurface
                }
            )
            member.expiryDateText?.let { InfoRow("Valid till", it) }
            InfoRow("Last visit", member.lastVisitText)

            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GymSphereButton(onClick = onRenewClick, modifier = Modifier.weight(1f).height(48.dp)) {
                    Text("Renew", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(onClick = onEditClick, modifier = Modifier.weight(1f).height(48.dp)) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Edit")
                }
            }
        }
    }
}

@Composable
private fun PtCard(
    pkg: PtPackage?,
    onMarkSession: () -> Unit,
    onStart: () -> Unit,
    onAddSessions: () -> Unit,
    onCancel: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }

    GymSphereCard(modifier = Modifier.fillMaxWidth(), containerColor = Color.White) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(PtOrangeLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = PtOrange, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    "Personal Training",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                if (pkg != null) {
                    Box {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "PT options")
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text("Add more sessions") },
                                leadingIcon = { Icon(Icons.Default.Add, contentDescription = null) },
                                onClick = { menuOpen = false; onAddSessions() }
                            )
                            DropdownMenuItem(
                                text = { Text("Cancel PT", color = MaterialTheme.colorScheme.error) },
                                leadingIcon = { Icon(Icons.Default.Close, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                                onClick = { menuOpen = false; onCancel() }
                            )
                        }
                    }
                }
            }

            if (pkg == null) {
                Text("No active PT package", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                OutlinedButton(onClick = onStart, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Start PT package")
                }
            } else {
                Text("Trainer: ${pkg.trainerName}", style = MaterialTheme.typography.bodyMedium)

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        pkg.remainingSessions.toString(),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = if (pkg.remainingSessions <= 2) PtOrange else MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "of ${pkg.totalSessions} sessions left",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
                LinearProgressIndicator(
                    progress = { pkg.progress },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    color = PtOrange,
                    trackColor = PtOrangeLight
                )
                Text(
                    "Started ${pkg.startedText} · ${formatIndianCurrency(pkg.amount)} paid",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )

                GymSphereButton(
                    onClick = onMarkSession,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    containerColor = PtOrange
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Mark session done", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SessionHistoryCard(sessions: List<PtSession>) {
    GymSphereCard(modifier = Modifier.fillMaxWidth(), containerColor = Color.White) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("PT session history", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            if (sessions.isEmpty()) {
                Text(
                    "No PT sessions yet",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                sessions.forEachIndexed { index, session ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp).padding(top = 2.dp))
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(session.sessionText, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text("with ${session.trainerName}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            session.notes?.let {
                                Text(it, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    if (index != sessions.lastIndex) {
                        HorizontalDivider(color = Color(0xFFEEEEEE))
                    }
                }
            }
        }
    }
}

// ------------------------------------------------------------------ helpers

/** Bottom sheet used by Mark session / Start package / Add sessions. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PtSheet(
    title: String,
    subtitle: String,
    confirmLabel: String,
    isSaving: Boolean,
    error: String?,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                if (subtitle.isNotBlank()) {
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                }
            }
            content()
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            GymSphereButton(
                onClick = onConfirm,
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(confirmLabel, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String, valueColor: Color = MaterialTheme.colorScheme.onSurface) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        Spacer(Modifier.width(12.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = valueColor, textAlign = TextAlign.End)
    }
}

/** Opens the same Renew sheet used on the Renewals tab. */
private fun MemberOverviewDto.toRenewalMember() = RenewalMember(
    id = id,
    name = name,
    phone = phone?.takeIf { it.isNotBlank() },
    email = email?.takeIf { it.isNotBlank() },
    gymName = "",
    planType = planType,
    trainingType = trainingType,
    daysLeft = daysLeft ?: 0,
    expiryText = expiryText
)

/** "Ravi Kumar" -> "RK" */
private fun initialsOf(name: String): String =
    name.split(" ").filter { it.isNotBlank() }.take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "?" }