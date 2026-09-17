package com.djphy.gymsphere.features.reports.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.djphy.gymsphere.core.designsystem.*
import com.djphy.gymsphere.features.dashboard.ui.DashboardBottomNavigation

@Composable
fun ReportsScreen(
    onNavigateToDashboard: () -> Unit = {},
    onNavigateToMembers: () -> Unit = {},
    onNavigateToAttendance: () -> Unit = {},
    onNavigateToRenewals: () -> Unit = {}
) {
    Scaffold(
        bottomBar = {
            DashboardBottomNavigation(
                currentRoute = "Reports",
                onHomeClick = onNavigateToDashboard,
                onMembersClick = onNavigateToMembers,
                onQRScanClick = onNavigateToAttendance,
                onRenewalsClick = onNavigateToRenewals,
                onReportsClick = {}
            )
        },
        containerColor = Background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                ReportsHeader()
            }
            item {
                ReportsActions()
            }
            item {
                SummaryCard(
                    title = "Total Collections",
                    amount = "₹42,500",
                    change = "+12.5% vs last month",
                    icon = Icons.Default.AccountBalanceWallet,
                    iconBackgroundColor = Color(0xFFE8F5E9),
                    iconColor = Color(0xFF4CAF50)
                )
            }
            item {
                SummaryCard(
                    title = "Active Members",
                    amount = "1,248",
                    change = "+45 new this period",
                    icon = Icons.Default.Groups,
                    iconBackgroundColor = Color(0xFFE3F2FD),
                    iconColor = Color(0xFF2196F3)
                )
            }
            item {
                PendingRenewalsCard()
            }
            item {
                MembershipGrowthSection()
            }
            item {
                EarningsSplitSection()
            }
            item {
                RecentCollectionsSection()
            }
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun ReportsHeader() {
    Column {
        Text(
            "Reports & Analytics",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Performance metrics and collection data.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )
    }
}

@Composable
fun ReportsActions() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, Color.LightGray),
            colors = CardDefaults.outlinedCardColors(containerColor = Color.White)
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Last 30 Days", style = MaterialTheme.typography.bodyMedium)
                Icon(Icons.Default.DateRange, contentDescription = null, tint = Color.Gray)
            }
        }
        GymSphereButton(
            onClick = {},
            modifier = Modifier.fillMaxWidth(),
            containerColor = Color(0xFF0052CC) // Blue color from screenshot
        ) {
            Icon(Icons.Default.FileDownload, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Export to Excel")
        }
    }
}

@Composable
fun SummaryCard(
    title: String,
    amount: String,
    change: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconBackgroundColor: Color,
    iconColor: Color
) {
    GymSphereCard(modifier = Modifier.fillMaxWidth(), containerColor = Color.White) {
        Row(
            modifier = Modifier.padding(20.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.labelLarge, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                Text(amount, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.TrendingUp,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(change, style = MaterialTheme.typography.labelSmall, color = iconColor)
                }
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(iconBackgroundColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconColor)
            }
        }
    }
}

@Composable
fun PendingRenewalsCard() {
    GymSphereCard(modifier = Modifier.fillMaxWidth(), containerColor = Color.White) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Left border indicator
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(60.dp)
                    .align(Alignment.CenterStart)
                    .background(
                        Color(0xFFD32F2F),
                        RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp)
                    )
            )
            Row(
                modifier = Modifier.padding(20.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.padding(start = 8.dp).weight(1f)) {
                    Text("Pending Renewals", style = MaterialTheme.typography.labelLarge, color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("86", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Requires follow-up", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFFFEBEE)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFD32F2F))
                }
            }
        }
    }
}

@Composable
fun MembershipGrowthSection() {
    GymSphereCard(modifier = Modifier.fillMaxWidth(), containerColor = Color.White) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Membership Growth", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                IconButton(onClick = {}) {
                    Icon(Icons.Default.MoreVert, contentDescription = null)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            // Placeholder for Line Chart
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(Color(0xFFF1F3F4), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    // Simple representation of a line chart
                    val path = androidx.compose.ui.graphics.Path().apply {
                        moveTo(0f, size.height * 0.7f)
                        quadraticTo(size.width * 0.2f, size.height * 0.65f, size.width * 0.4f, size.height * 0.7f)
                        quadraticTo(size.width * 0.6f, size.height * 0.75f, size.width * 0.8f, size.height * 0.4f)
                        quadraticTo(size.width * 0.9f, size.height * 0.2f, size.width, size.height * 0.3f)
                    }
                    drawPath(
                        path = path,
                        color = Color(0xFF0052CC),
                        style = Stroke(width = 3.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                    )
                }
            }
        }
    }
}

@Composable
fun EarningsSplitSection() {
    GymSphereCard(modifier = Modifier.fillMaxWidth(), containerColor = Color.White) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Earnings Split", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(24.dp))
            
            // Donut Chart
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(150.dp)) {
                    val strokeWidth = 15.dp.toPx()
                    // Strength Memberships (Blue) - 65%
                    drawArc(
                        color = Color(0xFF0052CC),
                        startAngle = -90f,
                        sweepAngle = 234f, // 360 * 0.65
                        useCenter = false,
                        style = Stroke(strokeWidth)
                    )
                    // Cardio & Classes (Green) - 35%
                    drawArc(
                        color = Color(0xFF2E7D32),
                        startAngle = 144f, // -90 + 234
                        sweepAngle = 126f, // 360 * 0.35
                        useCenter = false,
                        style = Stroke(strokeWidth)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("65%", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("Strength", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            EarningsSplitItem(
                label = "Strength Memberships",
                amount = "₹27,625",
                color = Color(0xFF0052CC)
            )
            Spacer(modifier = Modifier.height(8.dp))
            EarningsSplitItem(
                label = "Cardio & Classes",
                amount = "₹14,875",
                color = Color(0xFF2E7D32)
            )
        }
    }
}

@Composable
fun EarningsSplitItem(label: String, amount: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
            Spacer(modifier = Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium)
        }
        Text(amount, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun RecentCollectionsSection() {
    GymSphereCard(modifier = Modifier.fillMaxWidth(), containerColor = Color.White) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Recent Collections", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                TextButton(onClick = {}) {
                    Text("View All")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Member", style = MaterialTheme.typography.labelSmall, color = Color.Gray, modifier = Modifier.weight(1.5f))
                Text("Plan Type", style = MaterialTheme.typography.labelSmall, color = Color.Gray, modifier = Modifier.weight(1f))
                Text("Date", style = MaterialTheme.typography.labelSmall, color = Color.Gray, modifier = Modifier.weight(0.7f))
            }
            
            HorizontalDivider(color = Color(0xFFEEEEEE))
            
            CollectionItem("John Doe", "Annual Strength", "Oct 24 2023", "JD")
            CollectionItem("Sarah Smith", "Monthly Cardio", "Oct 24 2023", null)
            CollectionItem("Mike Johnson", "Quarterly All-Access", "Oct 23 2023", "MJ")
        }
    }
}

@Composable
fun CollectionItem(name: String, plan: String, date: String, initials: String?) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(modifier = Modifier.weight(1.5f), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFEEEEEE)),
                contentAlignment = Alignment.Center
            ) {
                if (initials != null) {
                    Text(initials, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Gray)
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(name, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
        }
        Text(plan, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        Text(date, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(0.7f), color = Color.Gray)
    }
}
