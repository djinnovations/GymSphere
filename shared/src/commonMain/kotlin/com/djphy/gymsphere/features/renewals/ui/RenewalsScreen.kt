package com.djphy.gymsphere.features.renewals.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.djphy.gymsphere.features.dashboard.ui.DashboardBottomNavigation
import com.djphy.gymsphere.features.renewals.RenewalsViewModel
import com.djphy.gymsphere.features.renewals.ui.components.RenewSheet
import com.djphy.gymsphere.features.renewals.ui.components.RenewalListItem
import com.djphy.gymsphere.features.renewals.ui.components.rememberReminderActions

@Composable
fun RenewalsScreen(
    viewModel: RenewalsViewModel = viewModel(factory = RenewalsViewModel.Factory),
    onNavigateToDashboard: () -> Unit = {},
    onNavigateToMembers: () -> Unit = {},
    onNavigateToAttendance: () -> Unit = {},
    onNavigateToReports: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val reminderActions = rememberReminderActions(onError = viewModel::showMessage)

    // Fresh data every time the tab opens
    LaunchedEffect(Unit) { viewModel.loadRenewals() }

    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onMessageShown()
        }
    }

    Scaffold(
        bottomBar = {
            DashboardBottomNavigation(
                currentRoute = "Renewals",
                onHomeClick = onNavigateToDashboard,
                onMembersClick = onNavigateToMembers,
                onQRScanClick = onNavigateToAttendance,
                onReportsClick = onNavigateToReports
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { RenewalsHeader() }
            item {
                RenewalTabs(
                    uiState = uiState,
                    onTabSelected = viewModel::onTabSelected
                )
            }

            val members = uiState.visibleMembers
            when {
                uiState.isLoading && members.isEmpty() -> item {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                members.isEmpty() -> item {
                    Text(
                        text = if (uiState.selectedTab == RenewalTab.ExpiringSoon) {
                            "No memberships expiring in the next 7 days"
                        } else {
                            "No expired memberships"
                        },
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(32.dp)
                    )
                }
                else -> items(members, key = { it.id }) { member ->
                    Column {
                        RenewalListItem(
                            member = member,
                            onCall = { reminderActions.call(member) },
                            onEmail = { reminderActions.email(member) },
                            onRenew = { viewModel.onRenewClick(member) }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(top = 12.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    // Renew form (shown when the owner taps Renew on a member)
    uiState.renewalForm?.let { form ->
        RenewSheet(
            form = form,
            onPlanSelected = viewModel::onRenewPlanSelected,
            onProgramSelected = viewModel::onRenewProgramSelected,
            onAmountChange = viewModel::onRenewAmountChange,
            onConfirm = viewModel::onConfirmRenew,
            onDismiss = viewModel::onRenewDismiss
        )
    }
}

@Composable
private fun RenewalsHeader() {
    Column(modifier = Modifier.padding(top = 16.dp)) {
        Text("Renewals", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text(
            "Call or email members to renew their membership.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RenewalTabs(
    uiState: RenewalsUiState,
    onTabSelected: (RenewalTab) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = uiState.selectedTab == RenewalTab.ExpiringSoon,
            onClick = { onTabSelected(RenewalTab.ExpiringSoon) },
            label = { Text("Expiring Soon (${uiState.expiringSoon.size})") }
        )
        FilterChip(
            selected = uiState.selectedTab == RenewalTab.Expired,
            onClick = { onTabSelected(RenewalTab.Expired) },
            label = { Text("Expired (${uiState.expired.size})") }
        )
    }
}