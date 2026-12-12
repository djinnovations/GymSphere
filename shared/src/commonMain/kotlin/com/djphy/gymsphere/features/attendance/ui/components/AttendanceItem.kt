package com.djphy.gymsphere.features.attendance.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.djphy.gymsphere.core.designsystem.ActiveGreen
import com.djphy.gymsphere.core.designsystem.ExpiredRed
import com.djphy.gymsphere.features.attendance.AttendanceMember
import com.djphy.gymsphere.features.attendance.AttendanceStatus

@Composable
fun AttendanceItem(member: AttendanceMember) {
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
            // TODO: load member.avatarUrl with Coil when you add photos
            Text(member.name.take(1).uppercase())
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(member.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.Gray)
                Spacer(modifier = Modifier.width(4.dp))
                Text(member.time, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }
        }
        StatusBadge(member.status)
    }
}

@Composable
private fun StatusBadge(status: AttendanceStatus) {
    val style = status.badgeStyle()
    Surface(shape = RoundedCornerShape(4.dp), color = style.background) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(style.icon, contentDescription = null, tint = style.content, modifier = Modifier.size(12.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(status.name, style = MaterialTheme.typography.labelSmall, color = style.content)
        }
    }
}

private data class BadgeStyle(val background: Color, val content: Color, val icon: ImageVector)

private fun AttendanceStatus.badgeStyle(): BadgeStyle = when (this) {
    AttendanceStatus.Active -> BadgeStyle(ActiveGreen.copy(alpha = 0.1f), ActiveGreen, Icons.Default.CheckCircle)
    AttendanceStatus.Expired -> BadgeStyle(ExpiredRed.copy(alpha = 0.1f), ExpiredRed, Icons.Default.Warning)
    AttendanceStatus.Pending -> BadgeStyle(Color.LightGray.copy(alpha = 0.3f), Color.Gray, Icons.Default.Schedule)
}
