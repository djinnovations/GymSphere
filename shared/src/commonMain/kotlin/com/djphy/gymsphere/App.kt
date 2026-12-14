package com.djphy.gymsphere

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.djphy.gymsphere.core.designsystem.GymSphereTheme
import com.djphy.gymsphere.features.attendance.ui.AttendanceScreen
import com.djphy.gymsphere.features.auth.AuthViewModel
import com.djphy.gymsphere.features.auth.ui.LoginFlow
import com.djphy.gymsphere.features.dashboard.ui.DashboardScreen
import com.djphy.gymsphere.features.members.details.MemberDetailsScreen
import com.djphy.gymsphere.features.members.edit.EditMemberScreen
import com.djphy.gymsphere.features.members.ui.AddMemberScreen
import com.djphy.gymsphere.features.members.ui.MembersScreen
import com.djphy.gymsphere.features.onboarding.OnboardingViewModel
import com.djphy.gymsphere.features.onboarding.data.model.ProgramDto
import com.djphy.gymsphere.features.onboarding.ui.AddProgramScreen
import com.djphy.gymsphere.features.onboarding.ui.GymRegistrationScreen
import com.djphy.gymsphere.features.renewals.ui.RenewalsScreen
import com.djphy.gymsphere.features.reports.ui.ReportsScreen

// BackHandler is platform specific, we'll use a simple Expect/Actual or platform-specific check if needed
// But for KMP with Compose, we usually use BackHandler from androidx.activity.compose if on Android
// Since this is commonMain, we might need a custom implementation or check if the library provides it.
// Actually, JetBrains provides one now in newer versions. Let's try if it works.

@Composable
expect fun BackHandler(enabled: Boolean = true, onBack: () -> Unit)

sealed class Screen {
    object Onboarding : Screen()
    object Login : Screen()
    data class AddProgram(val program: ProgramDto? = null) : Screen()
    object Dashboard : Screen()
    object AddMember : Screen()
    object Members : Screen()
    object Attendance : Screen()
    object Reports : Screen()
    object Renewals : Screen()
    data class MemberDetails(val memberId: String) : Screen()
    data class EditMember(val memberId: String) : Screen()
}

@Composable
fun App(
    authViewModel: AuthViewModel = viewModel()
) {
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()

    GymSphereTheme {

        when (authState) {

            AuthUiState.Loading -> {
                SplashScreen()
            }

            AuthUiState.Authenticated -> {
                AuthenticatedApp()
            }

            AuthUiState.NotAuthenticated -> {
                LoginFlow()
            }

            is AuthUiState.Error -> {
                LoginFlow()
            }
        }
    }
}

@Composable
private fun AuthenticatedApp() {

    var currentScreen by remember {
        mutableStateOf<Screen>(Screen.Dashboard)
    }
    val onboardingViewModel: OnboardingViewModel = viewModel()

    BackHandler(
        enabled = currentScreen !is Screen.Dashboard
    ) {
        when (val screen = currentScreen) {
            is Screen.AddProgram -> {
                currentScreen = Screen.Onboarding
            }

            is Screen.MemberDetails -> {
                currentScreen = Screen.Members
            }

            is Screen.EditMember -> {
                currentScreen = Screen.MemberDetails(screen.memberId)
            }

            is Screen.Reports, Screen.Renewals,
            Screen.Onboarding, Screen.AddMember,
            Screen.Members, Screen.Attendance -> {
                currentScreen = Screen.Dashboard
            }

            else -> Unit
        }
    }

    when (val screen = currentScreen) {

        is Screen.Dashboard -> DashboardScreen(
            onAddMemberClick = {
                currentScreen = Screen.AddMember
            },
            onNavigateToAttendance = {
                currentScreen = Screen.Attendance
            },
            onNavigateToReports = {
                currentScreen = Screen.Reports
            },
            onNavigateToMembers = {
                currentScreen = Screen.Members
            },
            onNavigateToRenewals = {
                currentScreen = Screen.Renewals
            },
            onNavigateToGymProfile = {
                currentScreen = Screen.Onboarding
            }
        )

        is Screen.AddMember -> AddMemberScreen(
            onBack = {
                currentScreen = Screen.Members
            }
        )

        is Screen.Members -> MembersScreen(
            onNavigateToDashboard = {
                currentScreen = Screen.Dashboard
            },
            onNavigateToAttendance = {
                currentScreen = Screen.Attendance
            },
            onNavigateToReports = {
                currentScreen = Screen.Reports
            },
            onNavigateToRenewals = {
                currentScreen = Screen.Renewals
            },
            onAddMemberClick = {
                currentScreen = Screen.AddMember
            },
            onNavigateToGymProfile = {
                currentScreen = Screen.Onboarding
            },
            onMemberClick = { memberId ->
                currentScreen = Screen.MemberDetails(memberId)
            }
        )

        is Screen.MemberDetails -> MemberDetailsScreen(
            memberId = screen.memberId,
            onBack = {
                currentScreen = Screen.Members
            },
            onEditClick = { memberId ->
                currentScreen = Screen.EditMember(memberId)
            }
        )

        is Screen.EditMember -> EditMemberScreen(
            memberId = screen.memberId,
            onBack = {
                currentScreen = Screen.MemberDetails(screen.memberId)
            }
        )

        is Screen.Attendance -> AttendanceScreen(
            onNavigateToDashboard = {
                currentScreen = Screen.Dashboard
            },
            onNavigateToReports = {
                currentScreen = Screen.Reports
            },
            onNavigateToMembers = {
                currentScreen = Screen.Members
            },
            onNavigateToRenewals = {
                currentScreen = Screen.Renewals
            },
            onNavigateToGymProfile = {
                currentScreen = Screen.Onboarding
            }
        )

        is Screen.Reports -> ReportsScreen(
            onNavigateToDashboard = { currentScreen = Screen.Dashboard },
            onNavigateToAttendance = { currentScreen = Screen.Attendance },
            onNavigateToMembers = { currentScreen = Screen.Members },
            onNavigateToRenewals = { currentScreen = Screen.Renewals }
        )

        is Screen.Renewals -> RenewalsScreen(
            onNavigateToDashboard = {
                currentScreen = Screen.Dashboard
            },
            onNavigateToMembers = {
                currentScreen = Screen.Members
            },
            onNavigateToAttendance = {
                currentScreen = Screen.Attendance
            },
            onNavigateToReports = {
                currentScreen = Screen.Reports
            }
        )

        is Screen.Onboarding -> GymRegistrationScreen(
            isEditMode = true,
            viewModel = onboardingViewModel,
            onAddProgramClick = {
                currentScreen = Screen.AddProgram()
            },
            onEditProgramClick = { program ->
                currentScreen = Screen.AddProgram(program)
            },
            onComplete = {
                onboardingViewModel.clearPassword()
                currentScreen = Screen.Dashboard
            }
        )

        is Screen.AddProgram -> AddProgramScreen(
            programToEdit = screen.program,
            onBack = {
                currentScreen = Screen.Onboarding
            },
            onSave = { program ->
                println("onSave")
                if (screen.program != null) {
                    onboardingViewModel.updateProgram(program)
                } else {
                    onboardingViewModel.addProgram(program)
                }
                currentScreen = Screen.Onboarding
            }
        )

        else -> {}
    }
}