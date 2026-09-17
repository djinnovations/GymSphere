package com.djphy.gymsphere.features.dashboard.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.djphy.gymsphere.core.designsystem.*
import com.djphy.gymsphere.features.dashboard.DashboardUiState
import com.djphy.gymsphere.features.dashboard.DashboardViewModel
import com.djphy.gymsphere.features.dashboard.MemberRenewal

fun formatIndianCurrency(amount: Double): String {
    val rounded = kotlin.math.round(amount).toLong()

    val isNegative = rounded < 0
    val number = kotlin.math.abs(rounded)

    val digits = number.toString()

    if (digits.length <= 3) {
        return "₹${if (isNegative) "-" else ""}$digits"
    }

    val lastThree = digits.takeLast(3)
    val remaining = digits.dropLast(3)

    val formattedRemaining = remaining
        .reversed()
        .chunked(2)
        .joinToString(",")
        .reversed()

    return "₹${if (isNegative) "-" else ""}$formattedRemaining,$lastThree"
}

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = viewModel(), // Simple instantiation for now
    onAddMemberClick: () -> Unit = {},
    onNavigateToAttendance: () -> Unit = {},
    onNavigateToReports: () -> Unit = {},
    onNavigateToMembers: () -> Unit = {},
    onNavigateToGymProfile: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refresh()
    }

    Scaffold(
        topBar = {
            DashboardTopBar(
                gymName = uiState.gymName,
                onProfileClick = onNavigateToGymProfile
            )
        },
        bottomBar = {
            DashboardBottomNavigation(
                currentRoute = "Home",
                onQRScanClick = onNavigateToAttendance,
                onReportsClick = onNavigateToReports,
                onMembersClick = onNavigateToMembers
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                DashboardHeader(uiState.connectionStatus)
            }
            item {
                QuickActionsRow(
                    onAddMemberClick = onAddMemberClick,
                    onQRScanClick = onNavigateToAttendance
                )
            }
            item {
                EarningsCard(
                    title = "Lifetime Earnings",
                    amount = formatIndianCurrency(uiState.lifetimeEarnings),
                    icon = Icons.Default.ShoppingCart,
                    containerColor = Color.White,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            }
            item {
                EarningsCard(
                    title = "Monthly Earnings (Nov)",
                    amount = formatIndianCurrency(uiState.monthlyEarnings),
                    subtitle = uiState.monthlyGrowth,
                    icon = Icons.Default.ArrowUpward,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            }
            item {
                MembersSummaryRow(
                    activeCount = uiState.activeMembers,
                    expiredCount = uiState.expiredMembers
                )
            }
            item {
                RevenueGrowthSection()
            }
            item {
                UrgentRenewalsSection(uiState.urgentRenewals)
            }
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardTopBar(
    gymName: String,
    onProfileClick: () -> Unit
) {
    TopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = gymName.ifBlank { "Gym" },
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        actions = {
            IconButton(
                onClick = onProfileClick,
                modifier = Modifier
                    .padding(end = 8.dp)
                    .size(40.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.LightGray),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Gym profile",
                        tint = Color.DarkGray,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        ),
        windowInsets = WindowInsets.statusBars
    )
}

@Composable
fun DashboardHeader(status: String) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Dashboard",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
            GymSphereBadge(
                text = status,
                containerColor = if (status == "Supabase Connected") Color(0xFFE8F5E9) else Color(0xFFFFF3E0),
                contentColor = if (status == "Supabase Connected") Color(0xFF2E7D32) else Color(0xFFE65100)
            )
        }
        Text(
            "Overview of IronPulse operations.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun QuickActionsRow(
    onAddMemberClick: () -> Unit,
    onQRScanClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GymSphereButton(
            onClick = onQRScanClick,
            modifier = Modifier.weight(1f),
            containerColor = MaterialTheme.colorScheme.primary
        ) {
            Icon(Icons.Default.Search, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("QR Scan")
        }
        GymSphereButton(
            onClick = onAddMemberClick,
            modifier = Modifier.weight(1f),
            containerColor = Color.White,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Add Member")
        }
    }
}

@Composable
fun EarningsCard(
    title: String,
    amount: String,
    subtitle: String? = null,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    contentColor: Color
) {
    GymSphereCard(
        containerColor = containerColor,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = contentColor.copy(alpha = 0.7f))
                Spacer(modifier = Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.labelLarge, color = contentColor.copy(alpha = 0.7f))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(amount, style = MaterialTheme.typography.displayLarge, color = contentColor)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = contentColor.copy(alpha = 0.9f))
            }
        }
    }
}

@Composable
fun MembersSummaryRow(activeCount: Int, expiredCount: Int) {
    GymSphereCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ActiveGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Active Members", style = MaterialTheme.typography.bodyMedium)
                }
                Text(activeCount.toString(), style = MaterialTheme.typography.headlineMedium)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = ExpiredRed)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Expired/Overdue", style = MaterialTheme.typography.bodyMedium)
                }
                Text(expiredCount.toString(), style = MaterialTheme.typography.headlineMedium, color = ExpiredRed)
            }
        }
    }
}

@Composable
fun RevenueGrowthSection() {
    GymSphereCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Revenue Growth", style = MaterialTheme.typography.headlineMedium)
                GymSphereBadge("YTD 2024", Color.LightGray.copy(alpha = 0.3f), Color.DarkGray)
            }
            Spacer(modifier = Modifier.height(24.dp))
            // Placeholder for Chart
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .background(Color.LightGray.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Text("Chart Placeholder", color = Color.Gray)
            }
        }
    }
}

@Composable
fun UrgentRenewalsSection(renewals: List<MemberRenewal>) {
    GymSphereCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Notifications, contentDescription = null, tint = ExpiredRed)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Urgent Renewals", style = MaterialTheme.typography.headlineMedium)
                }
                GymSphereBadge("< 3 Days", ExpiredRed.copy(alpha = 0.1f), ExpiredRed)
            }
            Spacer(modifier = Modifier.height(16.dp))
            renewals.forEach { renewal ->
                RenewalItem(renewal)
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
            }
            TextButton(
                onClick = {},
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("View All")
            }
        }
    }
}

@Composable
fun RenewalItem(renewal: MemberRenewal) {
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
            Text(renewal.name.take(1))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(renewal.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            Text(renewal.expiryText, style = MaterialTheme.typography.labelSmall, color = ExpiredRed)
        }
        IconButton(onClick = {}) {
            Icon(Icons.Default.Send, contentDescription = "Send Reminder", tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun DashboardBottomNavigation(
    currentRoute: String,
    onHomeClick: () -> Unit = {},
    onMembersClick: () -> Unit = {},
    onQRScanClick: () -> Unit = {},
    onRenewalsClick: () -> Unit = {},
    onReportsClick: () -> Unit = {}
) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            icon = { Icon(Icons.Default.Home, contentDescription = null) },
            label = { Text("Home") },
            selected = currentRoute == "Home",
            onClick = onHomeClick
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Groups, contentDescription = null) },
            label = { Text("Members") },
            selected = currentRoute == "Members",
            onClick = onMembersClick
        )
        NavigationBarItem(
            icon = { 
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(Color.White, RoundedCornerShape(12.dp))
                        .border(1.dp, Color.LightGray.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            },
            label = { Text("") },
            selected = currentRoute == "QR",
            onClick = onQRScanClick
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Notifications, contentDescription = null) },
            label = { Text("Renewals") },
            selected = currentRoute == "Renewals",
            onClick = onRenewalsClick
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Assessment, contentDescription = null) },
            label = { Text("Reports") },
            selected = currentRoute == "Reports",
            onClick = onReportsClick
        )
    }
}
