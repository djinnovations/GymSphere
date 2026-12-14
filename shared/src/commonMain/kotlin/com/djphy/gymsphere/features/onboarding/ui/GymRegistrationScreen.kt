package com.djphy.gymsphere.features.onboarding.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.djphy.gymsphere.core.designsystem.*
import com.djphy.gymsphere.features.members.ui.ModernTextField
import com.djphy.gymsphere.features.onboarding.OnboardingEvent
import com.djphy.gymsphere.features.onboarding.OnboardingViewModel
import com.djphy.gymsphere.features.onboarding.data.model.ProgramDto
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun GymRegistrationScreen(
    viewModel: OnboardingViewModel = viewModel(),
    isEditMode: Boolean = false,
    onAddProgramClick: () -> Unit,
    onEditProgramClick: (ProgramDto) -> Unit,
    onComplete: () -> Unit,
) {
    println("GymRegistrationScreen - isEditMode- $isEditMode")
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    // True while the "saved" message is showing, so Save can't be tapped twice
    var isClosing by remember { mutableStateOf(false) }

    LaunchedEffect(isEditMode) {
        viewModel.initialize(isEditMode)
    }
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                OnboardingEvent.RegistrationSuccess -> {
                    onComplete()
                }

                OnboardingEvent.ProfileUpdateSuccess -> {
                    isClosing = true
                    scope.launch {
                        snackbarHostState.showSnackbar("Gym profile & programs saved")
                    }
                    delay(1500)          // let the owner see the message
                    onComplete()
                }
            }
        }
    }

    // Any error (missing fields, network, Supabase) -> snackbar
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onErrorShown()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            Column(modifier = Modifier.padding(16.dp).navigationBarsPadding()) {
                GymSphereButton(
                    onClick = {
                        if (isEditMode) {
                            viewModel.updateProfile()
                        } else {
                            viewModel.completeSetup()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    enabled = !uiState.isLoading && !isClosing
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text(
                            if (isEditMode)
                                "Update Profile & Programs info"
                            else "Complete Setup & Launch Gym",
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                if (!isEditMode) {
                    Button(
                        onClick = {
                            viewModel.saveAsDraft()
                            scope.launch {
                                snackbarHostState.showSnackbar("Draft saved successfully!")
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF1F3F4),
                            contentColor = Color.DarkGray
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Save as Draft", fontWeight = FontWeight.SemiBold)
                    }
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
            Spacer(modifier = Modifier.height(16.dp))

            HeaderSection(isEditMode)

            FacilityProfileSection(uiState, viewModel, isEditMode)

            ProgramsHeaderSection(onAddProgramClick)

            uiState.programs.forEach { program ->
                ProgramCard(
                    program = program,
                    onEdit = { onEditProgramClick(program) },
                    onDelete = { viewModel.removeProgram(program) }
                )
            }

            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
fun HeaderSection(isEditMode: Boolean) {
    Column {
        Text(
            if (isEditMode) "Update Gym Profile" else "Gym Registration",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            if (isEditMode)
                "Update your facility profile, programs, and pricing."
            else
                "Set up your facility profile, programs, and pricing structure.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )
    }
}

@Composable
fun FacilityProfileSection(uiState: com.djphy.gymsphere.features.onboarding.OnboardingUiState, viewModel: OnboardingViewModel, isEditMode: Boolean) {
    GymSphereCard(modifier = Modifier.fillMaxWidth(), containerColor = Color.White) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFE3F2FD)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Storefront, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Facility Profile", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Basic information about your gym branch", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }
            }

            ModernTextField(
                value = uiState.gymName,
                onValueChange = viewModel::onGymNameChange,
                label = "Gym Name",
                placeholder = "IronForge Athletics",
                leadingIcon = Icons.Default.FitnessCenter,
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { /* Focus handled by platform, no explicit focus manager used here */ })
            )

            ModernTextField(
                value = uiState.branch,
                onValueChange = viewModel::onBranchChange,
                label = "Branch / Location",
                placeholder = "Downtown Hub (Main)",
                leadingIcon = Icons.Default.LocationOn,
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { /* Focus handled by platform */ })
            )

            ModernTextField(
                value = uiState.email,
                onValueChange = viewModel::onEmailChange,
                label = "Business Email",
                placeholder = "contact@ironforge.fit",
                leadingIcon = Icons.Default.Email,
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )

            ModernTextField(
                value = uiState.phone,
                onValueChange = viewModel::onPhoneChange,
                label = "Phone Number",
                placeholder = "+91 98765 43210",
                leadingIcon = Icons.Default.Phone,
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )

            if (!isEditMode) {
                ModernTextField(
                    value = uiState.password,
                    onValueChange = viewModel::onPasswordChange,
                    label = "Admin Password",
                    placeholder = "Create a secure password",
                    leadingIcon = Icons.Default.Lock,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
                )
            }
        }
    }
}

@Composable
fun ProgramsHeaderSection(onAddClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("Programs & Pricing", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Configure monthly rates and tiered packages", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        }

        Button(
            onClick = onAddClick,
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE8EAF6), contentColor = Color(0xFF3F51B5)),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Add\nProgram", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, lineHeight = 12.sp)
        }
    }
}

@Composable
fun ProgramCard(program: ProgramDto, onEdit: () -> Unit, onDelete: () -> Unit) {
    GymSphereCard(modifier = Modifier.fillMaxWidth(), containerColor = Color.White) {
        Box {
            // Blue indicator on the side
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(100.dp)
                    .align(Alignment.CenterEnd)
                    .background(Color(0xFF0052CC), RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp))
            )

            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(32.dp).clip(RoundedCornerShape(6.dp)).background(Color(0xFFE3F2FD)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = Color(0xFF2196F3), modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(program.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(program.description ?: "", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    }
                    Row {
                        IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.Gray, modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = Color.Gray, modifier = Modifier.size(20.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PricingBadge("Monthly", null, program.monthly_rate, "/mo")
                    if (program.quarterly_rate != null) {
                        val discount = calculateDiscount(program.monthly_rate, program.quarterly_rate, 3)
                        PricingBadge("Quarterly", discount, program.quarterly_rate, "/qtr")
                    }
                    if (program.bi_annual_rate != null) {
                        val discount = calculateDiscount(program.monthly_rate, program.bi_annual_rate, 6)
                        PricingBadge("Bi-Annual", discount, program.bi_annual_rate, "/half")
                    }
                    if (program.annual_rate != null) {
                        val discount = calculateDiscount(program.monthly_rate, program.annual_rate, 12)
                        PricingBadge("Annual", discount, program.annual_rate, "/yr")
                    }
                }
            }
        }
    }
}

private fun calculateDiscount(monthlyRate: Double, tieredRate: Double, months: Int): String? {
    if (monthlyRate <= 0) return null
    val standardPrice = monthlyRate * months
    if (tieredRate >= standardPrice) return null

    val discountPercent = ((standardPrice - tieredRate) / standardPrice) * 100
    return if (discountPercent > 0) "${discountPercent.toInt()}%" else null
}

@Composable
fun PricingBadge(label: String, discount: String?, price: Double, suffix: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (discount != null) Color(0xFFE8F5E9) else Color(0xFFF1F3F4),
        modifier = Modifier.width(120.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.Gray, fontSize = 9.sp)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (discount != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(discount, style = MaterialTheme.typography.labelSmall, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold, fontSize = 10.sp)
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("OFF", style = MaterialTheme.typography.labelSmall, color = Color(0xFF2E7D32), fontSize = 7.sp)
                    }
                } else {
                    Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(10.dp), tint = Color.Gray)
                }

                Text(
                    "₹${price.toInt()}$suffix",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    softWrap = false,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}