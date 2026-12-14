package com.djphy.gymsphere.features.pt.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.djphy.gymsphere.features.dashboard.ui.formatIndianCurrency
import com.djphy.gymsphere.features.members.ui.ModernTextField

/**
 * Trainer + sessions + amount fields. Used by Add Member and by
 * "Start PT package" / "Add more sessions" on Member Details.
 *
 * @param showTrainer false for "Add more sessions" (trainer stays the same).
 */
@Composable
fun PtPackageFields(
    trainerName: String,
    sessions: String,
    amount: String,
    trainerSuggestions: List<String>,
    onTrainerChange: (String) -> Unit,
    onSessionsChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    showTrainer: Boolean = true,
    amountLabel: String = "Total amount paid (₹)"
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (showTrainer) {
            ModernTextField(
                value = trainerName,
                onValueChange = onTrainerChange,
                label = "Trainer name",
                placeholder = "e.g. Ravi",
                leadingIcon = Icons.Default.Person,
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )

            // Tap a trainer used before, so the same trainer isn't spelt two ways in reports
            val matching = trainerSuggestions.filter {
                trainerName.isBlank() || (it.contains(trainerName.trim(), ignoreCase = true) &&
                    !it.equals(trainerName.trim(), ignoreCase = true))
            }
            if (matching.isNotEmpty()) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    matching.take(10).forEach { name ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFE8EAF6),
                            modifier = Modifier.clickable { onTrainerChange(name) }
                        ) {
                            Text(
                                name,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF3F51B5),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ModernTextField(
                value = sessions,
                onValueChange = onSessionsChange,
                label = "Sessions",
                placeholder = "12",
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                modifier = Modifier.weight(0.8f)
            )
            ModernTextField(
                value = amount,
                onValueChange = onAmountChange,
                label = amountLabel,
                placeholder = "6000",
                suffix = "₹",
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                modifier = Modifier.weight(1.2f)
            )
        }

        // "₹500 per session" – for reference only
        val count = sessions.toIntOrNull()?.takeIf { it > 0 }
        val total = amount.toDoubleOrNull()
        if (count != null && total != null && total > 0) {
            Text(
                "${formatIndianCurrency(total / count)} per session",
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
    }
}
