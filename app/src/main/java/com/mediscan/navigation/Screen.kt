package com.mediscan.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object Scanner : Screen("scanner")
    object ManualVerification : Screen("manual_verification")
    object VerificationResult : Screen("verification_result/{code}") {
        fun createRoute(code: String): String = "verification_result/${android.net.Uri.encode(code)}"
    }
    object History : Screen("history")
    object Report : Screen("report?prefillName={prefillName}&prefillBatch={prefillBatch}") {
        fun createRoute(prefillName: String? = null, prefillBatch: String? = null): String {
            val name = android.net.Uri.encode(prefillName ?: "")
            val batch = android.net.Uri.encode(prefillBatch ?: "")
            return "report?prefillName=$name&prefillBatch=$batch"
        }
    }
    object Alerts : Screen("alerts")
}
