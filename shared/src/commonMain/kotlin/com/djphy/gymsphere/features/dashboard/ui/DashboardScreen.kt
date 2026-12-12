package com.djphy.gymsphere.features.dashboard.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.djphy.gymsphere.core.designsystem.*
import com.djphy.gymsphere.features.dashboard.DashboardUiState
import com.djphy.gymsphere.features.dashboard.DashboardViewModel
import com.djphy.gymsphere.features.renewals.RenewalMember
import com.djphy.gymsphere.features.renewals.RenewalsViewModel
import com.djphy.gymsphere.features.renewals.ui.components.ReminderActions
import com.djphy.gymsphere.features.renewals.ui.components.RenewalListItem
import com.djphy.gymsphere.features.renewals.ui.components.rememberReminderActions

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
    renewalsViewModel: RenewalsViewModel = viewModel(factory = RenewalsViewModel.Factory),
    onAddMemberClick: () -> Unit = {},
    onNavigateToAttendance: () -> Unit = {},
    onNavigateToReports: () -> Unit = {},
    onNavigateToMembers: () -> Unit = {},
    onNavigateToRenewals: () -> Unit = {},
    onNavigateToGymProfile: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val renewalsState by renewalsViewModel.uiState.collectAsStateWithLifecycle()
    val reminderActions = rememberReminderActions(onError = {})

    LaunchedEffect(Unit) {
        viewModel.refresh()
        renewalsViewModel.loadRenewals()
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
                onMembersClick = onNavigateToMembers,
                onRenewalsClick = onNavigateToRenewals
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
                    title = if (uiState.monthLabel.isBlank()) "Monthly Earnings" else "Monthly Earnings (${uiState.monthLabel})",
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
                RevenueGrowthSection(
                    year = uiState.revenueYear,
                    monthlyRevenue = uiState.revenueByMonth
                )
            }
            item {
                UrgentRenewalsSection(
                    renewals = renewalsState.urgent,
                    isLoading = renewalsState.isLoading,
                    reminderActions = reminderActions,
                    onViewAllClick = onNavigateToRenewals
                )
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

private val MONTH_NAMES = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun",
    "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
)

@Composable
fun RevenueGrowthSection(year: Int, monthlyRevenue: List<Double>) {
    GymSphereCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Revenue Growth", style = MaterialTheme.typography.headlineMedium)
                if (year > 0) {
                    GymSphereBadge("YTD $year", Color.LightGray.copy(alpha = 0.3f), Color.DarkGray)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Total: ${formatIndianCurrency(monthlyRevenue.sum())}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (monthlyRevenue.isEmpty() || monthlyRevenue.all { it == 0.0 }) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No payments recorded this year yet", color = Color.Gray)
                }
            } else {
                // The last bar is always the current (still in-progress) month.
                val currentIndex = monthlyRevenue.lastIndex

                // Which bar's amount is shown. Starts on the current month,
                // changes when the owner taps a bar, resets when new data loads.
                var selectedIndex by remember(monthlyRevenue) { mutableStateOf(currentIndex) }

                val primary = MaterialTheme.colorScheme.primary
                val maxValue = monthlyRevenue.max()
                val textMeasurer = rememberTextMeasurer()
                val valueStyle = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .pointerInput(monthlyRevenue) {
                            detectTapGestures { tap ->
                                val slotWidth = size.width.toFloat() / monthlyRevenue.size
                                selectedIndex = (tap.x / slotWidth).toInt()
                                    .coerceIn(0, monthlyRevenue.lastIndex)
                            }
                        }
                ) {
                    val labelSpace = 28.dp.toPx()              // room above the tallest bar for the amount
                    val chartHeight = size.height - labelSpace
                    val slotWidth = size.width / monthlyRevenue.size
                    val barWidth = slotWidth * 0.6f

                    // 1. Bars: current month = full colour, tapped month = medium, rest = light
                    monthlyRevenue.forEachIndexed { index, value ->
                        val barHeight = (value / maxValue).toFloat() * chartHeight
                        val color = when (index) {
                            currentIndex -> primary
                            selectedIndex -> primary.copy(alpha = 0.6f)
                            else -> primary.copy(alpha = 0.3f)
                        }
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(
                                x = index * slotWidth + (slotWidth - barWidth) / 2,
                                y = size.height - barHeight
                            ),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(4.dp.toPx())
                        )
                    }

                    // 2. Amount above the selected bar
                    val selectedValue = monthlyRevenue[selectedIndex]
                    val label = textMeasurer.measure(formatIndianCurrency(selectedValue), valueStyle)
                    val selectedBarHeight = (selectedValue / maxValue).toFloat() * chartHeight
                    val barCenterX = selectedIndex * slotWidth + slotWidth / 2
                    val labelX = (barCenterX - label.size.width / 2f)
                        .coerceIn(0f, (size.width - label.size.width).coerceAtLeast(0f)) // keep inside the card
                    val labelY = size.height - selectedBarHeight - label.size.height - 4.dp.toPx()
                    drawText(label, topLeft = Offset(labelX, labelY))
                }

                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    monthlyRevenue.indices.forEach { i ->
                        val isSelected = i == selectedIndex
                        Text(
                            text = MONTH_NAMES[i],
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Tap a bar to see its amount",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
fun UrgentRenewalsSection(
    renewals: List<RenewalMember>,
    isLoading: Boolean,
    reminderActions: ReminderActions,
    onViewAllClick: () -> Unit
) {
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
            when {
                isLoading && renewals.isEmpty() -> CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(16.dp)
                )
                renewals.isEmpty() -> Text(
                    "No renewals due in the next 3 days",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(16.dp)
                )
                else -> renewals.take(3).forEach { member ->
                    RenewalListItem(
                        member = member,
                        onCall = { reminderActions.call(member) },
                        onEmail = { reminderActions.email(member) }
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
            TextButton(
                onClick = onViewAllClick,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("View All")
            }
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