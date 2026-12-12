package com.djphy.gymsphere.features.renewals.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.djphy.gymsphere.core.designsystem.ExpiredRed
import com.djphy.gymsphere.features.renewals.RenewalMember

/**
 * One member row with Call and Email buttons, plus an optional Renew button.
 * Dashboard passes no onRenew (just call/email); Renewals screen passes it.
 */
@Composable
fun RenewalListItem(
    member: RenewalMember,
    onCall: () -> Unit,
    onEmail: () -> Unit,
    onRenew: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.LightGray),
            contentAlignment = Alignment.Center
        ) {
            Text(member.name.take(1).uppercase())
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(member.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            Text(
                member.expiryText,
                style = MaterialTheme.typography.labelSmall,
                color = if (member.daysLeft <= 3) ExpiredRed else Color(0xFFE65100)
            )
        }
        IconButton(onClick = onCall, enabled = member.phone != null) {
            Icon(
                Icons.Default.Call,
                contentDescription = "Call ${member.name}",
                tint = if (member.phone != null) MaterialTheme.colorScheme.primary else Color.LightGray
            )
        }
        IconButton(onClick = onEmail, enabled = member.email != null) {
            Icon(
                Icons.Default.Email,
                contentDescription = "Email ${member.name}",
                tint = if (member.email != null) MaterialTheme.colorScheme.primary else Color.LightGray
            )
        }
        if (onRenew != null) {
            FilledTonalButton(
                onClick = onRenew,
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                Text("Renew", fontWeight = FontWeight.Bold)
            }
        }
    }
}
