package com.djphy.gymsphere.features.members.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.djphy.gymsphere.core.designsystem.*
import com.djphy.gymsphere.features.dashboard.ui.DashboardBottomNavigation
import com.djphy.gymsphere.features.members.MemberFilter
import com.djphy.gymsphere.features.members.MembersViewModel
import com.djphy.gymsphere.features.members.MembershipStatus
import com.djphy.gymsphere.features.members.data.model.MemberOverviewDto
import com.djphy.gymsphere.features.members.expiryText
import com.djphy.gymsphere.features.members.status

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MembersScreen(
    viewModel: MembersViewModel = viewModel(),
    onNavigateToDashboard: () -> Unit = {},
    onNavigateToAttendance: () -> Unit = {},
    onNavigateToReports: () -> Unit = {},
    onNavigateToRenewals: () -> Unit = {},
    onNavigateToGymProfile: () -> Unit = {},
    onAddMemberClick: () -> Unit = {},
    onMemberClick: (memberId: String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Fresh list every time the tab opens (picks up new members and renewals)
    LaunchedEffect(Unit) { viewModel.loadMembers() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Members", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onNavigateToGymProfile) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Background)
            )
        },
        bottomBar = {
            DashboardBottomNavigation(
                currentRoute = "Members",
                onHomeClick = onNavigateToDashboard,
                onQRScanClick = onNavigateToAttendance,
                onReportsClick = onNavigateToReports,
                onRenewalsClick = onNavigateToRenewals,
                onMembersClick = {}
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddMemberClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.PersonAdd, contentDescription = "Add Member")
            }
        },
        containerColor = Background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            SearchBar(
                query = uiState.searchQuery,
                onQueryChange = viewModel::onSearchQueryChange
            )

            Spacer(modifier = Modifier.height(16.dp))

            FilterRow(
                selectedFilter = uiState.selectedFilter,
                onFilterSelected = viewModel::onFilterSelected,
                counts = Triple(uiState.totalCount, uiState.activeCount, uiState.atRiskCount)
            )

            Spacer(modifier = Modifier.height(16.dp))

            when {
                uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                uiState.errorMessage != null && uiState.members.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(uiState.errorMessage!!, color = Color.Gray, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = viewModel::loadMembers) { Text("Retry") }
                    }
                }
                uiState.filteredMembers.isEmpty() -> {
                    Text(
                        text = when {
                            uiState.searchQuery.isNotBlank() -> "No members match \"${uiState.searchQuery}\""
                            uiState.selectedFilter == MemberFilter.AtRisk -> "No at-risk members right now 🎉"
                            uiState.selectedFilter == MemberFilter.Active -> "No active members"
                            else -> "No members yet. Tap + to add your first member."
                        },
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(32.dp)
                    )
                }
                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(uiState.filteredMembers, key = { it.id }) { member ->
                            MemberCard(member, onClick = { onMemberClick(member.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchBar(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("Search by name or phone", color = Color.Gray) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
        trailingIcon = if (query.isNotEmpty()) {
            {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Close, contentDescription = "Clear search", tint = Color.Gray)
                }
            }
        } else null,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = Color.White,
            focusedContainerColor = Color.White,
            unfocusedBorderColor = Color.Transparent,
            focusedBorderColor = MaterialTheme.colorScheme.primary
        ),
        singleLine = true
    )
}

@Composable
fun FilterRow(
    selectedFilter: MemberFilter,
    onFilterSelected: (MemberFilter) -> Unit,
    counts: Triple<Int, Int, Int>
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            label = "All (${counts.first})",
            selected = selectedFilter == MemberFilter.All,
            onClick = { onFilterSelected(MemberFilter.All) },
            modifier = Modifier.weight(1f)
        )
        FilterChip(
            label = "Active (${counts.second})",
            selected = selectedFilter == MemberFilter.Active,
            onClick = { onFilterSelected(MemberFilter.Active) },
            modifier = Modifier.weight(1f)
        )
        FilterChip(
            label = "At-Risk (${counts.third})",
            selected = selectedFilter == MemberFilter.AtRisk,
            onClick = { onFilterSelected(MemberFilter.AtRisk) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun FilterChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else Color(0xFFF1F3F4),
        contentColor = if (selected) Color.White else Color.DarkGray
    ) {
        Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
    }
}

private val GreenText = Color(0xFF2E7D32)
private val AmberText = Color(0xFFE65100)
private val RedText = Color(0xFFD32F2F)

@Composable
fun MemberCard(member: MemberOverviewDto, onClick: () -> Unit = {}) {
    GymSphereCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        containerColor = Color.White
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Name, phone, status badge
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE8EAF6)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(initialsOf(member.name), fontWeight = FontWeight.Bold, color = Color(0xFF3F51B5))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        member.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.Gray)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            member.phone?.takeIf { it.isNotBlank() } ?: "No phone",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                StatusBadge(member.status)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Plan + expiry
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val plan = member.planType
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = if (plan != null) Color(0xFFE8EAF6) else Color(0xFFF1F3F4)
                ) {
                    Text(
                        plan ?: "No plan",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (plan != null) Color(0xFF3F51B5) else Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    member.expiryText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = when (member.status) {
                        MembershipStatus.ACTIVE -> Color.Gray
                        MembershipStatus.EXPIRING -> AmberText
                        MembershipStatus.EXPIRED -> RedText
                        MembershipStatus.NO_PLAN -> Color.Gray
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Last visit (red when 14+ days or never) + PT chip
            val visitWarning = member.daysSinceVisit == null || member.daysSinceVisit >= 14
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (visitWarning) Icons.Default.Warning else Icons.Default.Schedule,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = if (visitWarning) RedText else Color.Gray
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    "Last visit: ${member.lastVisitText}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (visitWarning) RedText else Color.Gray,
                    modifier = Modifier.weight(1f)
                )
                if (member.ptRemaining != null) {
                    Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFFFF3E0)) {
                        Text(
                            "PT · ${member.ptRemaining} left",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatusBadge(status: MembershipStatus) {
    val (color, bgColor) = when (status) {
        MembershipStatus.ACTIVE -> GreenText to Color(0xFFE8F5E9)
        MembershipStatus.EXPIRING -> AmberText to Color(0xFFFFF3E0)
        MembershipStatus.EXPIRED -> RedText to Color(0xFFFFEBEE)
        MembershipStatus.NO_PLAN -> Color.DarkGray to Color(0xFFF1F3F4)
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor
    ) {
        Text(
            status.label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

/** "Ravi Kumar" -> "RK", "darshan" -> "D" */
private fun initialsOf(name: String): String =
    name.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "?" }