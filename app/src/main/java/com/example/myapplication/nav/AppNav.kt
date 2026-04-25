package com.example.myapplication.nav

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.ui.advice.AdviceScreen
import com.example.myapplication.ui.home.HomeScreen
import com.example.myapplication.ui.journal.JournalScreen
import com.example.myapplication.ui.onboarding.PermissionsScreen
import com.example.myapplication.ui.settings.SettingsScreen
import com.example.myapplication.ui.status.StatusScreen

/**
 * Root navigation graph for the phone app. One [composable] entry per screen.
 * Each screen owns its own ViewModel and only receives navigation lambdas from here.
 */
@Composable
fun AppNav() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                onOpenStatus = { navController.navigate(Routes.STATUS) },
                onOpenJournal = { navController.navigate(Routes.JOURNAL) },
                onOpenAdvice = { navController.navigate(Routes.ADVICE) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                onOpenPermissions = { navController.navigate(Routes.PERMISSIONS) }
            )
        }
        composable(Routes.STATUS) {
            StatusScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.JOURNAL) {
            JournalScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.ADVICE) {
            AdviceScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.PERMISSIONS) {
            PermissionsScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
    }
}
