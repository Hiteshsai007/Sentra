package com.sentra.app.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sentra.app.ui.screens.ContactsScreen
import com.sentra.app.ui.screens.HomeScreen
import com.sentra.app.ui.screens.OnboardingScreen

object Routes {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val CONTACTS = "contacts"
}

@Composable
fun SentraNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.ONBOARDING
    ) {
        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onSetupComplete = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                onNavigateToContacts = {
                    navController.navigate(Routes.CONTACTS)
                }
            )
        }

        composable(Routes.CONTACTS) {
            ContactsScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
