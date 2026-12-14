package com.djphy.gymsphere.features.members.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.djphy.gymsphere.core.designsystem.GymSphereButton
import com.djphy.gymsphere.core.designsystem.GymSphereCard
import com.djphy.gymsphere.features.dashboard.ui.formatIndianCurrency
import com.djphy.gymsphere.features.members.AddMemberUiState
import com.djphy.gymsphere.features.members.AddMemberViewModel
import com.djphy.gymsphere.features.members.Gender
import com.djphy.gymsphere.features.members.HeightUnit
import com.djphy.gymsphere.features.members.PreferredTime
import com.djphy.gymsphere.features.members.SubscriptionPlan
import com.djphy.gymsphere.features.members.WeightUnit
import com.djphy.gymsphere.features.members.discountPercentFor
import com.djphy.gymsphere.features.members.priceFor
import com.djphy.gymsphere.features.onboarding.data.model.ProgramDto
import com.djphy.gymsphere.features.pt.ui.PtPackageFields

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMemberScreen(
    viewModel: AddMemberViewModel = viewModel(),
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()
    var showBmiInfo by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Fresh programs every time the screen opens (picks up changes from Gym Profile)
    LaunchedEffect(Unit) { viewModel.loadPrograms() }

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
                title = {
                    Column {
                        Text("Add New Member", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Register a new client and setup their subscription.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                windowInsets = WindowInsets.statusBars
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
                tonalElevation = 8.dp,
                shadowElevation = 16.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                GymSphereButton(
                    onClick = { viewModel.registerMember(onBack) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(56.dp),
                    enabled = !uiState.isLoading
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Register Member", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            SectionHeader(icon = Icons.Default.Person, title = "Personal Information", color = Color(0xFF0070EB))

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                ModernTextField(
                    value = uiState.name,
                    onValueChange = viewModel::onNameChange,
                    label = "Full Name",
                    placeholder = "John Doe",
                    leadingIcon = Icons.Default.PersonOutline
                )

                ModernTextField(
                    value = uiState.email,
                    onValueChange = viewModel::onEmailChange,
                    label = "Email Address",
                    placeholder = "john@example.com",
                    leadingIcon = Icons.Default.Email
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ModernTextField(
                        value = uiState.phone,
                        onValueChange = viewModel::onPhoneChange,
                        label = "Phone Number",
                        placeholder = "(555) 123-4567",
                        leadingIcon = Icons.Default.Phone,
                        modifier = Modifier.weight(1.4f)
                    )
                    ModernTextField(
                        value = uiState.age,
                        onValueChange = viewModel::onAgeChange,
                        label = "Age",
                        placeholder = "25",
                        modifier = Modifier.weight(0.6f)
                    )
                }

                GenderSelector(
                    selected = uiState.gender,
                    onSelected = viewModel::onGenderSelected
                )

                ModernTextField(
                    value = uiState.notes,
                    onValueChange = viewModel::onNotesChange,
                    label = "Notes / Bio (Optional)",
                    placeholder = "Any specific goals, injuries, or preferences...",
                    minLines = 3
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ModernTextField(
                        value = uiState.bloodGroup,
                        onValueChange = viewModel::onBloodGroupChange,
                        label = "Blood Group",
                        placeholder = "O+",
                        modifier = Modifier.weight(1f)
                    )
                    ModernTextField(
                        value = uiState.goal,
                        onValueChange = viewModel::onGoalChange,
                        label = "Goal",
                        placeholder = "Bulking",
                        modifier = Modifier.weight(1f)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Preferred Training Time", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PreferredTimeButton(
                            label = "Morning",
                            icon = Icons.Default.LightMode,
                            selected = uiState.preferredTime == PreferredTime.MORNING,
                            onClick = { viewModel.onPreferredTimeChange(PreferredTime.MORNING) },
                            modifier = Modifier.weight(1f)
                        )
                        PreferredTimeButton(
                            label = "Evening",
                            icon = Icons.Default.NightlightRound,
                            selected = uiState.preferredTime == PreferredTime.EVENING,
                            onClick = { viewModel.onPreferredTimeChange(PreferredTime.EVENING) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            SectionHeader(icon = Icons.Default.MonitorWeight, title = "Physical Details", color = Color(0xFF4CAF50))

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                UnitInputField(
                    value = uiState.weight,
                    onValueChange = viewModel::onWeightChange,
                    label = "Weight",
                    units = listOf("kg", "lbs"),
                    selectedUnit = uiState.weightUnit.name.lowercase(),
                    onUnitChange = { viewModel.onWeightUnitChange(WeightUnit.valueOf(it.uppercase())) }
                )

                UnitInputField(
                    value = uiState.height,
                    onValueChange = viewModel::onHeightChange,
                    label = "Height",
                    units = listOf("cm", "ft"),
                    selectedUnit = if (uiState.heightUnit == HeightUnit.FEET) "ft" else "cm",
                    onUnitChange = {
                        val unit = if (it == "ft") HeightUnit.FEET else HeightUnit.CM
                        viewModel.onHeightUnitChange(unit)
                    }
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    ModernTextField(
                        value = uiState.bodyFat,
                        onValueChange = viewModel::onBodyFatChange,
                        label = "Body Fat %",
                        placeholder = "15",
                        suffix = "%",
                        modifier = Modifier.weight(1f)
                    )

                    Box(
                        modifier = Modifier
                            .weight(1.2f)
                            .padding(top = 8.dp)
                            .height(64.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(uiState.bmiColor).copy(alpha = 0.1f))
                            .border(1.dp, Color(uiState.bmiColor).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .clickable { showBmiInfo = true }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("BMI: ${uiState.bmi}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(uiState.bmiColor))
                                Text(uiState.bmiCategory, style = MaterialTheme.typography.labelSmall, color = Color(uiState.bmiColor))
                            }
                            Icon(Icons.Default.Info, contentDescription = "Info", tint = Color(uiState.bmiColor), modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            SectionHeader(icon = Icons.Default.CreditCard, title = "Membership Plan", color = Color(0xFF673AB7))

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Duration", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                SubscriptionGrid(
                    selectedPlan = uiState.selectedPlan,
                    program = uiState.selectedProgram,
                    onPlanSelected = viewModel::onPlanSelected
                )

                Text("Plan Type", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                DynamicProgramSelector(
                    programs = uiState.programs,
                    isLoading = uiState.isLoadingPrograms,
                    selectedProgram = uiState.selectedProgram,
                    onProgramSelected = viewModel::onTrainingTypeSelected
                )
            }

            // ---------------- Personal Training (optional)
            SectionHeader(icon = Icons.Default.FitnessCenter, title = "Personal Training", color = Color(0xFFE65100))

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Add a PT package", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "Sessions with a trainer, paid upfront",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                    Switch(
                        checked = uiState.pt.enabled,
                        onCheckedChange = viewModel::onPtEnabledChange
                    )
                }

                if (uiState.pt.enabled) {
                    PtPackageFields(
                        trainerName = uiState.pt.trainerName,
                        sessions = uiState.pt.sessions,
                        amount = uiState.pt.amount,
                        trainerSuggestions = uiState.trainerSuggestions,
                        onTrainerChange = viewModel::onPtTrainerChange,
                        onSessionsChange = viewModel::onPtSessionsChange,
                        onAmountChange = viewModel::onPtAmountChange
                    )
                }
            }

            // ---------------- Total
            GymSphereCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = Color(0xFFF1F4F9)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Pre-filled with the chart price; the owner can type a lower (bargained) amount
                    ModernTextField(
                        value = uiState.membershipAmount,
                        onValueChange = viewModel::onMembershipAmountChange,
                        label = "Membership amount (${planDurationText(uiState.selectedPlan.months).removePrefix("for ")})",
                        suffix = "₹",
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Text(
                        "Chart price ${formatIndianCurrency(uiState.calculatedCost)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )
                    if (uiState.pt.enabled) {
                        TotalLine(
                            label = "Personal Training" +
                                    (uiState.pt.sessionsCount?.let { " ($it sessions)" } ?: ""),
                            amount = uiState.pt.amountDue
                        )
                        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Total Due Today", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                formatIndianCurrency(uiState.totalDue),   // "₹7,500"
                                style = MaterialTheme.typography.displayMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (!uiState.pt.enabled) {
                                Text(
                                    planDurationText(uiState.selectedPlan.months),  // "for 3 months"
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        if (showBmiInfo) {
            ModalBottomSheet(
                onDismissRequest = { showBmiInfo = false },
                sheetState = sheetState,
                containerColor = Color.White
            ) {
                BmiDetailsContent(uiState)
            }
        }
    }
}

@Composable
private fun TotalLine(label: String, amount: Double) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        Text(formatIndianCurrency(amount), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

/** Male / Female / Other – same look as the Morning / Evening buttons. Also used by Edit Member. */
@Composable
fun GenderSelector(selected: Gender?, onSelected: (Gender) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Gender", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Gender.entries.forEach { gender ->
                val isSelected = gender == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.White)
                        .border(
                            1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray.copy(alpha = 0.5f),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { onSelected(gender) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        gender.label,
                        color = if (isSelected) Color.White else Color.Black,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/** 1 -> "for 1 month", 3 -> "for 3 months", 12 -> "for 12 months" */
private fun planDurationText(months: Int): String =
    if (months == 1) "for 1 month" else "for $months months"

@Composable
fun SectionHeader(icon: ImageVector, title: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(color.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
    }
}

// ... (rest of imports)

@Composable
fun ModernTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    minLines: Int = 1,
    singleLine: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    suffix: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder, color = Color.LightGray) },
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        minLines = minLines,
        singleLine = singleLine,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        leadingIcon = leadingIcon?.let { { Icon(it, contentDescription = null, tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)) } },
        suffix = suffix?.let { { Text(it, fontWeight = FontWeight.Bold) } },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f),
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            unfocusedLabelColor = Color.Gray
        )
    )
}

@Composable
fun UnitInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    units: List<String>,
    selectedUnit: String,
    onUnitChange: (String) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(bottom = 4.dp))
            Row(
                modifier = Modifier
                    .height(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.LightGray.copy(alpha = 0.2f))
                    .padding(2.dp)
            ) {
                units.forEach { unit ->
                    val isSelected = unit == selectedUnit
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(44.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                            .clickable { onUnitChange(unit) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            unit,
                            color = if (isSelected) Color.White else Color.Gray,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            placeholder = { Text("0.0", color = Color.LightGray) },
            suffix = { Text(selectedUnit, fontWeight = FontWeight.Bold) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f)
            )
        )
    }
}

@Composable
fun PreferredTimeButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) MaterialTheme.colorScheme.primary else Color.White)
            .border(1.dp, if (selected) MaterialTheme.colorScheme.primary else Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = if (selected) Color.White else Color.Gray, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                label,
                color = if (selected) Color.White else Color.Black,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/** The four durations. Price and "Save x%" come from the selected program's own pricing. */
@Composable
fun SubscriptionGrid(
    selectedPlan: SubscriptionPlan,
    program: ProgramDto?,
    onPlanSelected: (SubscriptionPlan) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SubscriptionItem(
                plan = SubscriptionPlan.MONTHLY,
                program = program,
                selected = selectedPlan == SubscriptionPlan.MONTHLY,
                onClick = { onPlanSelected(SubscriptionPlan.MONTHLY) },
                modifier = Modifier.weight(1f)
            )
            SubscriptionItem(
                plan = SubscriptionPlan.THREE_MONTHS,
                program = program,
                selected = selectedPlan == SubscriptionPlan.THREE_MONTHS,
                onClick = { onPlanSelected(SubscriptionPlan.THREE_MONTHS) },
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SubscriptionItem(
                plan = SubscriptionPlan.SIX_MONTHS,
                program = program,
                selected = selectedPlan == SubscriptionPlan.SIX_MONTHS,
                onClick = { onPlanSelected(SubscriptionPlan.SIX_MONTHS) },
                modifier = Modifier.weight(1f)
            )
            SubscriptionItem(
                plan = SubscriptionPlan.ANNUAL,
                program = program,
                selected = selectedPlan == SubscriptionPlan.ANNUAL,
                onClick = { onPlanSelected(SubscriptionPlan.ANNUAL) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun SubscriptionItem(
    plan: SubscriptionPlan,
    program: ProgramDto?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val price = program?.priceFor(plan)
    val discount = program?.discountPercentFor(plan)   // null = gym gives no discount

    Box(
        modifier = modifier
            .height(72.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.05f) else Color.White)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else Color.LightGray.copy(alpha = 0.4f),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                plan.label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold
            )
            if (price != null) {
                Text(
                    formatIndianCurrency(price),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray,
                    fontSize = 11.sp
                )
            }
            if (discount != null) {
                Text(
                    "Save $discount%",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF2E7D32),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun DynamicProgramSelector(
    programs: List<ProgramDto>,
    selectedProgram: ProgramDto?,
    onProgramSelected: (ProgramDto) -> Unit,
    isLoading: Boolean = false
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (programs.isEmpty() && isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp).align(Alignment.CenterHorizontally),
                strokeWidth = 2.dp
            )
        } else if (programs.isEmpty()) {
            Text(
                "No programs yet. Add one in Gym Profile (tap the profile icon on the Dashboard).",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }

        programs.forEach { program ->
            ProgramSelectionItem(
                program = program,
                selected = selectedProgram?.id == program.id,
                onClick = { onProgramSelected(program) }
            )
        }
    }
}

@Composable
fun ProgramSelectionItem(
    program: ProgramDto,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.05f) else Color.White)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else Color.LightGray.copy(alpha = 0.4f),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) MaterialTheme.colorScheme.primary else Color.LightGray.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Bolt,
                    contentDescription = null,
                    tint = if (selected) Color.White else Color.Gray,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    program.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (selected) MaterialTheme.colorScheme.primary else Color.Black
                )
                Text(
                    program.description ?: "Base Rate: ₹${program.monthly_rate.toInt()}/mo",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
            if (selected) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
fun BmiDetailsContent(uiState: AddMemberUiState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("BMI Result", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(24.dp))

        // Gauge Visualization
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(200.dp)) {
            Canvas(modifier = Modifier.size(200.dp)) {
                val strokeWidth = 20.dp.toPx()

                // Draw background arc with sections
                drawArc(
                    color = Color(0xFF2196F3).copy(alpha = 0.2f),
                    startAngle = 180f,
                    sweepAngle = 45f,
                    useCenter = false,
                    style = Stroke(strokeWidth, cap = StrokeCap.Butt)
                )
                drawArc(
                    color = Color(0xFF4CAF50).copy(alpha = 0.2f),
                    startAngle = 225f,
                    sweepAngle = 45f,
                    useCenter = false,
                    style = Stroke(strokeWidth, cap = StrokeCap.Butt)
                )
                drawArc(
                    color = Color(0xFFFFC107).copy(alpha = 0.2f),
                    startAngle = 270f,
                    sweepAngle = 45f,
                    useCenter = false,
                    style = Stroke(strokeWidth, cap = StrokeCap.Butt)
                )
                drawArc(
                    color = Color(0xFFF44336).copy(alpha = 0.2f),
                    startAngle = 315f,
                    sweepAngle = 45f,
                    useCenter = false,
                    style = Stroke(strokeWidth, cap = StrokeCap.Butt)
                )

                // Highlight current section
                val bmi = uiState.bmi.toFloatOrNull() ?: 0f
                val angle = when {
                    bmi < 18.5f -> 180f + (bmi / 18.5f) * 45f
                    bmi < 25f -> 225f + ((bmi - 18.5f) / 6.5f) * 45f
                    bmi < 30f -> 270f + ((bmi - 25f) / 5f) * 45f
                    else -> 315f + ((bmi - 30f) / 10f).coerceAtMost(1f) * 45f
                }

                val highlightColor = Color(uiState.bmiColor)
                drawArc(
                    color = highlightColor,
                    startAngle = 180f,
                    sweepAngle = angle - 180f,
                    useCenter = false,
                    style = Stroke(strokeWidth, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Your BMI", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                Text(uiState.bmi, style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Black, color = Color(uiState.bmiColor))
                Text(uiState.bmiCategory, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(uiState.bmiColor))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            BmiLegendItem("Under", Color(0xFF2196F3))
            BmiLegendItem("Normal", Color(0xFF4CAF50))
            BmiLegendItem("Over", Color(0xFFFFC107))
            BmiLegendItem("Obese", Color(0xFFF44336))
        }

        Spacer(modifier = Modifier.height(32.dp))

        GymSphereCard(modifier = Modifier.fillMaxWidth(), containerColor = Color(0xFFF8F9FA)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Healthy BMI range", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                        Text("18.5 - 24.9", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Healthy weight for height", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                        Text(uiState.healthyWeightRange, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
                HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Action", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                    Text(uiState.bmiAction, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, color = if (uiState.bmiCategory == "Normal") Color(0xFF4CAF50) else Color(0xFFF44336))
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text("BMI table for adults", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "This is the World Health Organization's (WHO) recommended body weight based on BMI values for adults. It is used for both men and women, age 20 or older.",
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray
        )
        Spacer(modifier = Modifier.height(16.dp))

        BmiTable()

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun BmiLegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
    }
}

@Composable
fun BmiTable() {
    val items = listOf(
        "Severe Thinness" to "< 16",
        "Moderate Thinness" to "16 - 17",
        "Mild Thinness" to "17 - 18.5",
        "Normal" to "18.5 - 25",
        "Overweight" to "25 - 30",
        "Obese Class I" to "30 - 35",
        "Obese Class II" to "35 - 40",
        "Obese Class III" to "> 40"
    )

    Column(modifier = Modifier.fillMaxWidth().border(1.dp, Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(8.dp)).clip(RoundedCornerShape(8.dp))) {
        Row(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primary).padding(12.dp)) {
            Text("Classification", modifier = Modifier.weight(1f), color = Color.White, fontWeight = FontWeight.Bold)
            Text("BMI range - kg/m²", modifier = Modifier.weight(1f), color = Color.White, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
        }
        items.forEachIndexed { index, pair ->
            Row(modifier = Modifier.fillMaxWidth().background(if (index % 2 == 0) Color.Transparent else Color.LightGray.copy(alpha = 0.1f)).padding(12.dp)) {
                Text(pair.first, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                Text(pair.second, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.End)
            }
            if (index < items.size - 1) {
                HorizontalDivider(color = Color.LightGray.copy(alpha = 0.2f))
            }
        }
    }
}