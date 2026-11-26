package com.mediscan.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mediscan.ui.alerts.AlertsScreen
import com.mediscan.ui.alerts.AlertsViewModel
import com.mediscan.ui.auth.AuthViewModel
import com.mediscan.ui.auth.LoginScreen
import com.mediscan.ui.auth.RegisterScreen
import com.mediscan.ui.history.HistoryScreen
import com.mediscan.ui.history.HistoryViewModel
import com.mediscan.ui.home.HomeScreen
import com.mediscan.ui.manual.ManualVerificationScreen
import com.mediscan.ui.report.ReportScreen
import com.mediscan.ui.report.ReportViewModel
import com.mediscan.ui.result.VerificationResultScreen
import com.mediscan.ui.scanner.ScannerScreen
import com.mediscan.viewmodel.VerificationViewModel
import com.mediscan.viewmodel.ViewModelFactory

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val factory = ViewModelFactory(context)

    val authViewModel: AuthViewModel = viewModel(factory = factory)
    val verificationViewModel: VerificationViewModel = viewModel(factory = factory)
    val historyViewModel: HistoryViewModel = viewModel(factory = factory)
    val reportViewModel: ReportViewModel = viewModel(factory = factory)
    val alertsViewModel: AlertsViewModel = viewModel(factory = factory)

    val token by authViewModel.authToken.collectAsState()
    val startDestination = if (!token.isNullOrBlank()) Screen.Home.route else Screen.Login.route

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Login Screen
        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        // Register Screen
        composable(Screen.Register.route) {
            RegisterScreen(
                authViewModel = authViewModel,
                onRegisterSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                }
            )
        }

        // Home Dashboard Screen
        composable(Screen.Home.route) {
            HomeScreen(
                authViewModel = authViewModel,
                alertsViewModel = alertsViewModel,
                onNavigateToScanner = { navController.navigate(Screen.Scanner.route) },
                onNavigateToManual = { navController.navigate(Screen.ManualVerification.route) },
                onNavigateToHistory = { navController.navigate(Screen.History.route) },
                onNavigateToReport = { navController.navigate(Screen.Report.createRoute()) },
                onNavigateToAlerts = { navController.navigate(Screen.Alerts.route) },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }

        // Camera Scanner Screen
        composable(Screen.Scanner.route) {
            ScannerScreen(
                onCodeScanned = { code ->
                    navController.navigate(Screen.VerificationResult.createRoute(code)) {
                        popUpTo(Screen.Scanner.route) { inclusive = true }
                    }
                },
                onNavigateToManual = {
                    navController.navigate(Screen.ManualVerification.route)
                },
                onBack = { navController.popBackStack() }
            )
        }

        // Manual Verification Entry Screen
        composable(Screen.ManualVerification.route) {
            ManualVerificationScreen(
                onVerifyCode = { code ->
                    navController.navigate(Screen.VerificationResult.createRoute(code))
                },
                onNavigateToScanner = {
                    navController.navigate(Screen.Scanner.route) {
                        popUpTo(Screen.ManualVerification.route) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        // Verification Result Screen
        composable(
            route = Screen.VerificationResult.route,
            arguments = listOf(navArgument("code") { type = NavType.StringType })
        ) { backStackEntry ->
            val code = backStackEntry.arguments?.getString("code") ?: ""
            VerificationResultScreen(
                code = code,
                verificationViewModel = verificationViewModel,
                onNavigateToReport = { medName, batchNum ->
                    navController.navigate(Screen.Report.createRoute(medName, batchNum))
                },
                onVerifyAnother = {
                    navController.navigate(Screen.Scanner.route) {
                        popUpTo(Screen.VerificationResult.route) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        // Scan History Screen
        composable(Screen.History.route) {
            HistoryScreen(
                historyViewModel = historyViewModel,
                onNavigateToResult = { code ->
                    navController.navigate(Screen.VerificationResult.createRoute(code))
                },
                onBack = { navController.popBackStack() }
            )
        }

        // Report Suspicious Drug Screen
        composable(
            route = Screen.Report.route,
            arguments = listOf(
                navArgument("prefillName") {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument("prefillBatch") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            val prefillName = backStackEntry.arguments?.getString("prefillName")
            val prefillBatch = backStackEntry.arguments?.getString("prefillBatch")

            ReportScreen(
                reportViewModel = reportViewModel,
                prefillName = if (!prefillName.isNullOrBlank()) prefillName else null,
                prefillBatch = if (!prefillBatch.isNullOrBlank()) prefillBatch else null,
                onBack = { navController.popBackStack() }
            )
        }

        // Safety Alerts Screen
        composable(Screen.Alerts.route) {
            AlertsScreen(
                alertsViewModel = alertsViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
