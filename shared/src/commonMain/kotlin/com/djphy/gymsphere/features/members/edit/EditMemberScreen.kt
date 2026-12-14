package com.djphy.gymsphere.features.members.edit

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.djphy.gymsphere.core.designsystem.GymSphereButton
import com.djphy.gymsphere.core.designsystem.GymSphereCard
import com.djphy.gymsphere.features.members.PreferredTime
import com.djphy.gymsphere.features.members.ui.DynamicProgramSelector
import com.djphy.gymsphere.features.members.ui.GenderSelector
import com.djphy.gymsphere.features.members.ui.ModernTextField
import com.djphy.gymsphere.features.members.ui.PreferredTimeButton
import com.djphy.gymsphere.features.members.ui.SectionHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditMemberScreen(
    memberId: String,
    onBack: () -> Unit,
    viewModel: EditMemberViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(memberId) { viewModel.load(memberId) }

    // Saved -> back to Member Details (it reloads itself)
    LaunchedEffect(Unit) { viewModel.saved.collect { onBack() } }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onErrorShown()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Edit Member", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                windowInsets = WindowInsets.statusBars
            )
        },
        bottomBar = {
            if (!uiState.isLoading && uiState.loadError == null) {
                Surface(
                    modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
                    shadowElevation = 16.dp,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    GymSphereButton(
                        onClick = viewModel::save,
                        enabled = !uiState.isSaving,
                        modifier = Modifier.fillMaxWidth().padding(16.dp).height(56.dp)
                    ) {
                        if (uiState.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Save changes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        when {
            uiState.isLoading -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            uiState.loadError != null -> Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(uiState.loadError!!, color = Color.Gray, textAlign = TextAlign.Center)
                Spacer(Modifier.height(12.dp))
                Button(onClick = { viewModel.load(memberId) }) { Text("Retry") }
            }

            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Spacer(Modifier.height(4.dp))

                // ---------------- Personal
                SectionHeader(icon = Icons.Default.Person, title = "Personal Information", color = Color(0xFF0070EB))
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    ModernTextField(uiState.name, viewModel::onNameChange, "Full Name", leadingIcon = Icons.Default.PersonOutline)
                    ModernTextField(uiState.email, viewModel::onEmailChange, "Email Address", leadingIcon = Icons.Default.Email)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ModernTextField(
                            uiState.phone, viewModel::onPhoneChange, "Phone Number",
                            leadingIcon = Icons.Default.Phone,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.weight(1.4f)
                        )
                        ModernTextField(
                            uiState.age, viewModel::onAgeChange, "Age",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(0.6f)
                        )
                    }
                    GenderSelector(selected = uiState.gender, onSelected = viewModel::onGenderSelected)
                    ModernTextField(uiState.notes, viewModel::onNotesChange, "Notes / Bio (Optional)", minLines = 3)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ModernTextField(uiState.bloodGroup, viewModel::onBloodGroupChange, "Blood Group", modifier = Modifier.weight(1f))
                        ModernTextField(uiState.goal, viewModel::onGoalChange, "Goal", modifier = Modifier.weight(1f))
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Preferred Training Time", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            PreferredTimeButton(
                                label = "Morning", icon = Icons.Default.LightMode,
                                selected = uiState.preferredTime == PreferredTime.MORNING,
                                onClick = { viewModel.onPreferredTimeChange(PreferredTime.MORNING) },
                                modifier = Modifier.weight(1f)
                            )
                            PreferredTimeButton(
                                label = "Evening", icon = Icons.Default.NightlightRound,
                                selected = uiState.preferredTime == PreferredTime.EVENING,
                                onClick = { viewModel.onPreferredTimeChange(PreferredTime.EVENING) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // ---------------- Physical
                SectionHeader(icon = Icons.Default.MonitorWeight, title = "Physical Details", color = Color(0xFF4CAF50))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val number = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    ModernTextField(uiState.weight, viewModel::onWeightChange, "Weight", keyboardOptions = number, modifier = Modifier.weight(1f))
                    ModernTextField(uiState.height, viewModel::onHeightChange, "Height", keyboardOptions = number, modifier = Modifier.weight(1f))
                    ModernTextField(uiState.bodyFat, viewModel::onBodyFatChange, "Body Fat", suffix = "%", keyboardOptions = number, modifier = Modifier.weight(1f))
                }

                // ---------------- Membership (program only)
                SectionHeader(icon = Icons.Default.CreditCard, title = "Membership Plan", color = Color(0xFF673AB7))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Current duration: ${uiState.currentDuration.ifBlank { "—" }}. " +
                            "To change the duration or extend validity, use Renew on the member's page.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                    Text("Plan Type", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    DynamicProgramSelector(
                        programs = uiState.programs,
                        selectedProgram = uiState.selectedProgram,
                        onProgramSelected = viewModel::onProgramSelected
                    )
                }

                // ---------------- PT
                SectionHeader(icon = Icons.Default.FitnessCenter, title = "Personal Training", color = Color(0xFFE65100))
                val pkg = uiState.activePackage
                if (pkg == null) {
                    Text(
                        "No active PT package. You can start one from the member's page.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                } else {
                    GymSphereCard(modifier = Modifier.fillMaxWidth(), containerColor = Color(0xFFFFF3E0)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Trainer: ${pkg.trainerName}", fontWeight = FontWeight.SemiBold)
                            Text("${pkg.remainingSessions} of ${pkg.totalSessions} sessions left", color = Color.Gray)
                            OutlinedButton(
                                onClick = viewModel::onCancelPtClick,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Cancel PT", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (uiState.showCancelPtDialog) {
        val left = uiState.activePackage?.remainingSessions ?: 0
        AlertDialog(
            onDismissRequest = viewModel::onCancelPtDismiss,
            title = { Text("Cancel PT?") },
            text = {
                Text(
                    if (left > 0) "$left unused session${if (left == 1) "" else "s"} will be lost. " +
                        "No refund is recorded – the amount already paid stays in your revenue."
                    else "This PT package will be closed."
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::confirmCancelPt, enabled = !uiState.isCancellingPt) {
                    Text("Cancel PT", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::onCancelPtDismiss, enabled = !uiState.isCancellingPt) {
                    Text("Keep PT")
                }
            }
        )
    }
}
