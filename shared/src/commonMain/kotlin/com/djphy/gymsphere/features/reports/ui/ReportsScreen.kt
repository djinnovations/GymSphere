package com.djphy.gymsphere.features.reports.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.djphy.gymsphere.core.designsystem.*
import com.djphy.gymsphere.features.dashboard.ui.DashboardBottomNavigation
import com.djphy.gymsphere.features.dashboard.ui.formatIndianCurrency
import com.djphy.gymsphere.features.reports.ReportsViewModel
import com.djphy.gymsphere.features.reports.data.GrowthPoint
import com.djphy.gymsphere.features.reports.data.GymReport
import com.djphy.gymsphere.features.reports.data.PlanSplit
import com.djphy.gymsphere.features.reports.data.RecentPayment
import com.djphy.gymsphere.features.reports.data.ReportPeriod
import com.djphy.gymsphere.features.reports.export.rememberCsvSharer
import kotlin.math.round

private val BrandBlue = Color(0xFF0052CC)
private val UpGreen = Color(0xFF4CAF50)
private val DownRed = Color(0xFFD32F2F)

/** Colours for the Earnings Split donut – one per plan, in order. */
private val SplitColors = listOf(
    Color(0xFF0052CC), // blue
    Color(0xFF2E7D32), // green
    Color(0xFFF57C00), // orange
    Color(0xFF7B1FA2), // purple
    Color(0xFF00838F), // teal
    Color(0xFF9E9E9E)  // grey
)

private const val RECENT_PREVIEW_COUNT = 5

@Composable
fun ReportsScreen(
    viewModel: ReportsViewModel = viewModel(factory = ReportsViewModel.Factory),
    onNavigateToDashboard: () -> Unit = {},
    onNavigateToMembers: () -> Unit = {},
    onNavigateToAttendance: () -> Unit = {},
    onNavigateToRenewals: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val csvSharer = rememberCsvSharer()

    // Fresh data every time the tab opens
    LaunchedEffect(Unit) { viewModel.load() }

    // CSV ready -> open the share sheet
    LaunchedEffect(uiState.pendingExport) {
        val export = uiState.pendingExport ?: return@LaunchedEffect
        try {
            csvSharer.share(export.fileName, export.content)
        } catch (e: Exception) {
            println("CSV share error: ${e.message}")
            viewModel.showMessage("Couldn't open the share menu")
        }
        viewModel.onExportHandled()
    }

    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onMessageShown()
        }
    }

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
        snackbarHost = { SnackbarHost(snackbarHostState) },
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
                PeriodSelector(
                    selected = uiState.period,
                    onSelected = viewModel::onPeriodSelected
                )
                Spacer(modifier = Modifier.height(12.dp))
                ExportButton(
                    isExporting = uiState.isExporting,
                    onClick = viewModel::onExportClick
                )
                // Thin bar while switching period (old numbers stay visible)
                if (uiState.isLoading && uiState.report != null) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    )
                }
            }

            val report = uiState.report
            when {
                report == null && uiState.errorMessage != null -> item {
                    ErrorState(message = uiState.errorMessage!!, onRetry = viewModel::load)
                }

                report == null -> item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                else -> {
                    if (uiState.errorMessage != null) {
                        item {
                            Text(
                                uiState.errorMessage!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = DownRed
                            )
                        }
                    }
                    item { CollectionsCard(report) }
                    item { ActiveMembersCard(report) }
                    item {
                        PendingRenewalsCard(
                            count = uiState.pendingRenewals,
                            onClick = onNavigateToRenewals
                        )
                    }
                    item { MembershipGrowthSection(report.growth) }
                    item { EarningsSplitSection(report.split) }
                    item {
                        RecentCollectionsSection(
                            payments = report.recentPayments,
                            showAll = uiState.showAllPayments,
                            onToggleShowAll = viewModel::onToggleShowAllPayments
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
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

// ------------------------------------------------------------ period picker

/** Field that opens a bottom sheet with the period options. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeriodSelector(
    selected: ReportPeriod,
    onSelected: (ReportPeriod) -> Unit
) {
    var showSheet by remember { mutableStateOf(false) }

    OutlinedCard(
        onClick = { showSheet = true },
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
            Text(selected.label, style = MaterialTheme.typography.bodyMedium)
            Icon(Icons.Default.DateRange, contentDescription = "Change period", tint = Color.Gray)
        }
    }

    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color.White
        ) {
            Column(modifier = Modifier.padding(bottom = 24.dp)) {
                Text(
                    "Select period",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                )
                ReportPeriod.entries.forEach { period ->
                    val isSelected = period == selected
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showSheet = false
                                onSelected(period)
                            }
                            .background(if (isSelected) BrandBlue.copy(alpha = 0.06f) else Color.Transparent)
                            .padding(horizontal = 24.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            period.label,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected) BrandBlue else MaterialTheme.colorScheme.onSurface
                        )
                        if (isSelected) {
                            Icon(Icons.Default.Check, contentDescription = "Selected", tint = BrandBlue)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExportButton(isExporting: Boolean, onClick: () -> Unit) {
    GymSphereButton(
        onClick = { if (!isExporting) onClick() },
        modifier = Modifier.fillMaxWidth(),
        containerColor = BrandBlue
    ) {
        if (isExporting) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                color = Color.White,
                strokeWidth = 2.dp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Preparing CSV…")
        } else {
            Icon(Icons.Default.FileDownload, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Export CSV")
        }
    }
}

// ----------------------------------------------------------- summary cards

@Composable
fun CollectionsCard(report: GymReport) {
    val percent = report.collectionsChangePercent
    val (changeText, changeColor, trendIcon) = when {
        percent == null -> Triple("No collections in the previous period", Color.Gray, null)
        percent >= 0 -> Triple("+${formatPercent(percent)}% vs previous period", UpGreen, Icons.Default.TrendingUp)
        else -> Triple("${formatPercent(percent)}% vs previous period", DownRed, Icons.Default.TrendingDown)
    }
    SummaryCard(
        title = "Total Collections",
        amount = formatIndianCurrency(report.collections),
        change = changeText,
        changeColor = changeColor,
        trendIcon = trendIcon,
        icon = Icons.Default.AccountBalanceWallet,
        iconBackgroundColor = Color(0xFFE8F5E9),
        iconColor = UpGreen
    )
}

@Composable
fun ActiveMembersCard(report: GymReport) {
    val hasNew = report.newMembers > 0
    SummaryCard(
        title = "Active Members",
        amount = formatCount(report.activeMembers),
        change = if (hasNew) "+${report.newMembers} new this period" else "No new members this period",
        changeColor = if (hasNew) Color(0xFF2196F3) else Color.Gray,
        trendIcon = if (hasNew) Icons.Default.TrendingUp else null,
        icon = Icons.Default.Groups,
        iconBackgroundColor = Color(0xFFE3F2FD),
        iconColor = Color(0xFF2196F3)
    )
}

@Composable
fun SummaryCard(
    title: String,
    amount: String,
    change: String,
    changeColor: Color,
    trendIcon: ImageVector?,
    icon: ImageVector,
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
                    if (trendIcon != null) {
                        Icon(
                            trendIcon,
                            contentDescription = null,
                            tint = changeColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Text(change, style = MaterialTheme.typography.labelSmall, color = changeColor)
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
fun PendingRenewalsCard(count: Int?, onClick: () -> Unit) {
    GymSphereCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        containerColor = Color.White
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Left border indicator
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(60.dp)
                    .align(Alignment.CenterStart)
                    .background(DownRed, RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
            )
            Row(
                modifier = Modifier.padding(20.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.padding(start = 8.dp).weight(1f)) {
                    Text("Pending Renewals", style = MaterialTheme.typography.labelLarge, color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        count?.toString() ?: "–",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Expired or expiring in 7 days · Tap to follow up",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFFFEBEE)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = DownRed)
                }
            }
        }
    }
}

// --------------------------------------------------- membership growth line

@Composable
fun MembershipGrowthSection(points: List<GrowthPoint>) {
    GymSphereCard(modifier = Modifier.fillMaxWidth(), containerColor = Color.White) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Membership Growth", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "Total members, last 6 months",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (points.isEmpty() || points.all { it.totalMembers == 0 }) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(160.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No members yet", color = Color.Gray)
                }
            } else {
                val maxValue = points.maxOf { it.totalMembers }.coerceAtLeast(1)
                val textMeasurer = rememberTextMeasurer()
                val valueStyle = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                val gridColor = Color.LightGray.copy(alpha = 0.5f)

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                ) {
                    val topSpace = 24.dp.toPx()                   // room for the numbers above points
                    val chartBottom = size.height - 6.dp.toPx()
                    val chartHeight = chartBottom - topSpace
                    val slotWidth = size.width / points.size

                    val positions = points.mapIndexed { i, p ->
                        Offset(
                            x = i * slotWidth + slotWidth / 2,
                            y = topSpace + chartHeight * (1f - p.totalMembers.toFloat() / maxValue)
                        )
                    }

                    // Baseline
                    drawLine(gridColor, Offset(0f, chartBottom), Offset(size.width, chartBottom), 1.dp.toPx())

                    // Soft fill under the line
                    val area = Path().apply {
                        moveTo(positions.first().x, chartBottom)
                        positions.forEach { lineTo(it.x, it.y) }
                        lineTo(positions.last().x, chartBottom)
                        close()
                    }
                    drawPath(area, color = BrandBlue.copy(alpha = 0.12f))

                    // The line
                    val line = Path().apply {
                        moveTo(positions.first().x, positions.first().y)
                        positions.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    drawPath(
                        line,
                        color = BrandBlue,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )

                    // Dots + member count above each dot
                    positions.forEachIndexed { i, point ->
                        drawCircle(Color.White, radius = 5.dp.toPx(), center = point)
                        drawCircle(BrandBlue, radius = 5.dp.toPx(), center = point, style = Stroke(2.dp.toPx()))

                        val label = textMeasurer.measure(points[i].totalMembers.toString(), valueStyle)
                        drawText(
                            label,
                            topLeft = Offset(
                                x = point.x - label.size.width / 2f,
                                y = point.y - label.size.height - 6.dp.toPx()
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    points.forEachIndexed { i, p ->
                        val isCurrent = i == points.lastIndex
                        Text(
                            text = p.monthLabel,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                            color = if (isCurrent) BrandBlue else Color.Gray,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

// ------------------------------------------------------ earnings by plan

@Composable
fun EarningsSplitSection(split: List<PlanSplit>) {
    GymSphereCard(modifier = Modifier.fillMaxWidth(), containerColor = Color.White) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Earnings by Plan", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "Collections in this period, by membership plan",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )

            val total = split.sumOf { it.amount }
            if (split.isEmpty() || total <= 0.0) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No payments in this period", color = Color.Gray)
                }
            } else {
                Spacer(modifier = Modifier.height(24.dp))

                // Donut
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(150.dp)) {
                        val strokeWidth = 18.dp.toPx()
                        val inset = strokeWidth / 2
                        var startAngle = -90f
                        split.forEachIndexed { index, item ->
                            val sweep = (item.amount / total * 360).toFloat()
                            drawArc(
                                color = SplitColors[index % SplitColors.size],
                                startAngle = startAngle,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = Size(size.width - strokeWidth, size.height - strokeWidth),
                                style = Stroke(strokeWidth)
                            )
                            startAngle += sweep
                        }
                    }
                    // Biggest plan in the middle (list arrives sorted biggest first)
                    val top = split.first()
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "${percentOf(top.amount, total)}%",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            top.planName,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 100.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                split.forEachIndexed { index, item ->
                    EarningsSplitItem(
                        label = item.planName,
                        amount = formatIndianCurrency(item.amount),
                        percent = percentOf(item.amount, total),
                        color = SplitColors[index % SplitColors.size]
                    )
                    if (index != split.lastIndex) Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
fun EarningsSplitItem(label: String, amount: String, percent: Int, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
            Spacer(modifier = Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.width(6.dp))
            Text("$percent%", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }
        Text(amount, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}

// ------------------------------------------------------- recent payments

@Composable
fun RecentCollectionsSection(
    payments: List<RecentPayment>,
    showAll: Boolean,
    onToggleShowAll: () -> Unit
) {
    GymSphereCard(modifier = Modifier.fillMaxWidth(), containerColor = Color.White) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Recent Collections", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                if (payments.size > RECENT_PREVIEW_COUNT) {
                    TextButton(onClick = onToggleShowAll) {
                        Text(if (showAll) "Show Less" else "View All (${payments.size})")
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            if (payments.isEmpty()) {
                Text(
                    "No payments in this period",
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
                )
            } else {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                ) {
                    Text("Member", style = MaterialTheme.typography.labelSmall, color = Color.Gray, modifier = Modifier.weight(1.5f))
                    Text("Plan", style = MaterialTheme.typography.labelSmall, color = Color.Gray, modifier = Modifier.weight(1f))
                    Text(
                        "Amount",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.9f)
                    )
                }

                HorizontalDivider(color = Color(0xFFEEEEEE))

                val visible = if (showAll) payments else payments.take(RECENT_PREVIEW_COUNT)
                visible.forEach { payment ->
                    CollectionItem(payment)
                }
            }
        }
    }
}

@Composable
fun CollectionItem(payment: RecentPayment) {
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
                val initials = initialsOf(payment.memberName)
                if (initials.isNotEmpty()) {
                    Text(initials, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Gray)
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    payment.memberName,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(payment.dateText, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(payment.planType ?: "—", style = MaterialTheme.typography.bodySmall)
            payment.paymentType?.let { type ->
                Text(
                    type.replaceFirstChar { it.uppercase() },     // "renewal" -> "Renewal"
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
            }
        }
        Text(
            formatIndianCurrency(payment.amount),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.9f)
        )
    }
}

// ------------------------------------------------------------- misc

@Composable
private fun ErrorState(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(message, color = Color.Gray, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = onRetry) { Text("Retry") }
    }
}

/** 12.345 -> "12.3", -3.0 -> "-3.0" */
private fun formatPercent(value: Double): String = (round(value * 10) / 10).toString()

/** Share of [part] in [total] as a whole number, e.g. 65 */
private fun percentOf(part: Double, total: Double): Int =
    if (total <= 0.0) 0 else round(part / total * 100).toInt()

/** 1248 -> "1,248", 125000 -> "1,25,000" (Indian grouping, no ₹) */
private fun formatCount(value: Int): String = formatIndianCurrency(value.toDouble()).removePrefix("₹")

/** "Ravi Kumar" -> "RK", "sam" -> "S" */
private fun initialsOf(name: String): String =
    name.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }