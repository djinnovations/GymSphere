package com.djphy.gymsphere.features.renewals.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.djphy.gymsphere.core.designsystem.ExpiredRed
import com.djphy.gymsphere.core.designsystem.GymSphereButton
import com.djphy.gymsphere.core.designsystem.GymSphereCard
import com.djphy.gymsphere.features.dashboard.ui.formatIndianCurrency
import com.djphy.gymsphere.features.members.SubscriptionPlan
import com.djphy.gymsphere.features.members.discountPercentFor
import com.djphy.gymsphere.features.members.ui.DynamicProgramSelector
import com.djphy.gymsphere.features.members.ui.ModernTextField
import com.djphy.gymsphere.features.members.ui.SubscriptionGrid
import com.djphy.gymsphere.features.onboarding.data.model.ProgramDto
import com.djphy.gymsphere.features.renewals.ui.RenewalForm

/**
 * Renew form. Reuses the same Duration grid and Plan Type list as Add Member,
 * so the owner sees the exact same choices and prices.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RenewSheet(
    form: RenewalForm,
    onPlanSelected: (SubscriptionPlan) -> Unit,
    onProgramSelected: (ProgramDto) -> Unit,
    onAmountChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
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
                Text("Renew ${form.member.name}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(form.member.expiryText, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            }

            Text("Duration", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            // Same cards as Add Member: price + "Save x%" from the selected program's own pricing
            SubscriptionGrid(
                selectedPlan = form.plan,
                program = form.program,
                onPlanSelected = onPlanSelected
            )

            Text("Plan Type", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            if (form.isLoadingPrograms) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                DynamicProgramSelector(
                    programs = form.programs,
                    selectedProgram = form.program,
                    onProgramSelected = onProgramSelected
                )
            }

            GymSphereCard(modifier = Modifier.fillMaxWidth(), containerColor = Color(0xFFF1F4F9)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Amount to collect", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        // "3 Months · Save 22%" – the saving only shows if the gym set a discounted price
                        val discount = form.program?.discountPercentFor(form.plan)
                        Text(
                            if (discount != null) "${form.plan.label} · Save $discount%" else form.plan.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (discount != null) Color(0xFF2E7D32) else Color.Gray
                        )
                    }
                    Text(
                        formatIndianCurrency(form.amount ?: 0.0),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Pre-filled with the chart price; the owner can type a lower (bargained) amount
            ModernTextField(
                value = form.amountText,
                onValueChange = onAmountChange,
                label = "Amount collected",
                suffix = "₹",
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Text(
                "Chart price ${formatIndianCurrency(form.chartPrice)}",
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray
            )

            form.errorMessage?.let {
                Text(it, color = ExpiredRed, style = MaterialTheme.typography.bodySmall)
            }

            GymSphereButton(
                onClick = onConfirm,
                enabled = form.canConfirm,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                if (form.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Payment received - Renew", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}