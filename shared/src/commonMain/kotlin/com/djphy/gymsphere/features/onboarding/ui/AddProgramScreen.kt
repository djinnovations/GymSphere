package com.djphy.gymsphere.features.onboarding.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.djphy.gymsphere.core.designsystem.*
import com.djphy.gymsphere.features.members.ui.ModernTextField
import com.djphy.gymsphere.features.members.ui.SectionHeader
import com.djphy.gymsphere.features.onboarding.AddProgramViewModel
import com.djphy.gymsphere.features.onboarding.data.model.ProgramDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProgramScreen(
    viewModel: AddProgramViewModel = viewModel(),
    programToEdit: ProgramDto? = null,
    onBack: () -> Unit,
    onSave: (ProgramDto) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(programToEdit) {
        if (programToEdit != null) {
            viewModel.setInitialProgram(programToEdit)
        } else {
            viewModel.clearState()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            if (programToEdit != null) "Edit Membership Program" else "Add Membership Program",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (programToEdit != null) "Update this tier for your gym members." else "Configure a new tier for your gym members.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Background)
            )
        },
        bottomBar = {
            Column(modifier = Modifier.padding(16.dp).navigationBarsPadding()) {
                GymSphereButton(
                    onClick = {
                        viewModel.getProgramDto()?.let { onSave(it) }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (programToEdit != null) "Update Program" else "Save & Add Program", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                    Text("Cancel", color = Color.Gray)
                }
            }
        },
        containerColor = Background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            SectionHeader(icon = Icons.Default.Info, title = "Program Information", color = Color(0xFF0070EB))
            
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                ModernTextField(
                    value = uiState.name,
                    onValueChange = viewModel::onNameChange,
                    label = "Program Type",
                    placeholder = "e.g. CrossFit, Yoga & Pilates, Advanced...",
                    singleLine = true
                )
                ModernTextField(
                    value = uiState.description,
                    onValueChange = viewModel::onDescriptionChange,
                    label = "Full Access Description",
                    placeholder = "Describe what is included in this membership tier...",
                    minLines = 3
                )
            }

            SectionHeader(icon = Icons.Default.Payments, title = "Pricing Structure", color = Color(0xFF4CAF50))

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                ModernTextField(
                    value = uiState.monthlyRate,
                    onValueChange = viewModel::onMonthlyRateChange,
                    label = "Monthly Base Rate (₹)",
                    placeholder = "999",
                    suffix = "₹",
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next)
                )
                
                ModernTextField(
                    value = uiState.quarterlyRate,
                    onValueChange = viewModel::onQuarterlyRateChange,
                    label = "Quarterly Rate (3 months)",
                    placeholder = "2700",
                    suffix = "₹",
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next)
                )
                
                ModernTextField(
                    value = uiState.biAnnualRate,
                    onValueChange = viewModel::onBiAnnualRateChange,
                    label = "Bi-Annual Rate (6 months)",
                    placeholder = "5000",
                    suffix = "₹",
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next)
                )
                
                ModernTextField(
                    value = uiState.annualRate,
                    onValueChange = viewModel::onAnnualRateChange,
                    label = "Annual Rate (12 months)",
                    placeholder = "9000",
                    suffix = "₹",
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done)
                )
            }
            
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}
