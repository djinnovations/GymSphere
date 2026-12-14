package com.djphy.gymsphere.features.auth.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.djphy.gymsphere.BackHandler
import com.djphy.gymsphere.Screen
import com.djphy.gymsphere.features.onboarding.OnboardingViewModel
import com.djphy.gymsphere.features.onboarding.ui.AddProgramScreen
import com.djphy.gymsphere.features.onboarding.ui.GymRegistrationScreen

@Composable
fun LoginFlow() {
    var currentScreen by remember {
        mutableStateOf<Screen>(Screen.Login)
    }

    val onboardingViewModel: OnboardingViewModel = viewModel()

    when (val screen = currentScreen) {

        is Screen.Login -> {
            LoginScreen(
                onRegisterClick = {
                    currentScreen = Screen.Onboarding
                }
            )
        }

        is Screen.Onboarding -> {
            GymRegistrationScreen(
                viewModel = onboardingViewModel,

                onAddProgramClick = {
                    currentScreen = Screen.AddProgram()
                },

                onEditProgramClick = { program ->
                    currentScreen = Screen.AddProgram(program)
                },

                onComplete = {
                    onboardingViewModel.clearPassword()
                }
            )
        }

        // Add / edit a program while registering a new gym
        is Screen.AddProgram -> {
            AddProgramScreen(
                programToEdit = screen.program,
                onBack = {
                    currentScreen = Screen.Onboarding
                },
                onSave = { program ->
                    if (screen.program != null) {
                        onboardingViewModel.updateProgram(program)
                    } else {
                        onboardingViewModel.addProgram(program)
                    }
                    currentScreen = Screen.Onboarding
                }
            )
        }

        else -> {
            // Dashboard, Members, etc. are only reachable after login (AuthenticatedApp).
        }
    }

    BackHandler(
        enabled = currentScreen != Screen.Login
    ) {
        when (val screen = currentScreen) {

            is Screen.AddProgram -> {
                currentScreen = Screen.Onboarding
            }

            is Screen.Onboarding -> {
                currentScreen = Screen.Login
            }

            else -> Unit
        }
    }
}