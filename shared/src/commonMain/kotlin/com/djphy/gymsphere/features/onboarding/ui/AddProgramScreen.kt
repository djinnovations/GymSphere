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
import com.djphy.gymsphere.features.dashboard.ui.formatIndianCurrency
import com.djphy.gymsphere.features.members.ui.ModernTextField
import com.djphy.gymsphere.features.members.ui.SectionHeader
import com.djphy.gymsphere.features.onboarding.AddProgramViewModel
import com.djphy.gymsphere.features.onboarding.data.model.ProgramDto
import kotlin.math.roundToInt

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
                uiState.validationError?.let { error ->
                    Text(
                        error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    )
                }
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

                Text(
                    "Optional – leave a price empty if you don't offer a discount for that duration.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )

                Column {
                    ModernTextField(
                        value = uiState.quarterlyRate,
                        onValueChange = viewModel::onQuarterlyRateChange,
                        label = "Quarterly Rate (3 months)",
                        placeholder = "2700",
                        suffix = "₹",
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next)
                    )
                    PriceHint(entered = uiState.quarterlyRate, monthly = uiState.monthly, months = 3)
                }

                Column {
                    ModernTextField(
                        value = uiState.biAnnualRate,
                        onValueChange = viewModel::onBiAnnualRateChange,
                        label = "Bi-Annual Rate (6 months)",
                        placeholder = "5000",
                        suffix = "₹",
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next)
                    )
                    PriceHint(entered = uiState.biAnnualRate, monthly = uiState.monthly, months = 6)
                }

                Column {
                    ModernTextField(
                        value = uiState.annualRate,
                        onValueChange = viewModel::onAnnualRateChange,
                        label = "Annual Rate (12 months)",
                        placeholder = "9000",
                        suffix = "₹",
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done)
                    )
                    PriceHint(entered = uiState.annualRate, monthly = uiState.monthly, months = 12)
                }
            }

            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

/**
 * Grey/green line under a 3 / 6 / 12-month price field, e.g.
 *   empty  -> "Leave empty to charge full price: ₹1,500 (3 × monthly)"
 *   filled -> "22% off 3 × monthly (₹4,500)"
 */
@Composable
private fun PriceHint(entered: String, monthly: Double?, months: Int) {
    val enteredPrice = entered.toDoubleOrNull()
    val fullPrice = monthly?.let { it * months }

    val (text, color) = when {
        enteredPrice == null && fullPrice != null ->
            "Leave empty to charge full price: ${formatIndianCurrency(fullPrice)} ($months × monthly)" to Color.Gray
        enteredPrice == null ->
            "Leave empty to charge the full monthly price × $months" to Color.Gray
        fullPrice == null -> "" to Color.Gray
        enteredPrice < fullPrice -> {
            val off = ((fullPrice - enteredPrice) / fullPrice * 100).roundToInt()
            "$off% off $months × monthly (${formatIndianCurrency(fullPrice)})" to Color(0xFF2E7D32)
        }
        enteredPrice == fullPrice -> "Same as paying monthly – no discount" to Color.Gray
        else -> "More than $months × monthly (${formatIndianCurrency(fullPrice)})" to Color(0xFFE65100)
    }

    if (text.isNotEmpty()) {
        Text(
            text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(start = 4.dp, top = 4.dp)
        )
    }
}