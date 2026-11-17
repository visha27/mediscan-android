package com.mediscan.utils

object Constants {
    /**
     * Backend API Base URL.
     * - Android Emulator: "http://10.0.2.2:5000/api/" (routes to host machine port 5000)
     * - Physical Device via Wi-Fi: "http://<HOST_IP>:5000/api/" (e.g. "http://192.168.1.5:5000/api/")
     * - Production: Update with your deployed backend server URL
     */
    const val BASE_URL = "http://localhost:5000/api/"

    const val DATASTORE_PREFS_NAME = "mediscan_preferences"
    const val KEY_AUTH_TOKEN = "jwt_auth_token"
    const val KEY_USER_ID = "user_id"
    const val KEY_USER_NAME = "user_name"
    const val KEY_USER_EMAIL = "user_email"
    const val KEY_USER_ROLE = "user_role"

    // Verification Result Statuses
    const val STATUS_GENUINE = "genuine"
    const val STATUS_SUSPICIOUS = "suspicious"
    const val STATUS_EXPIRED = "expired"
    const val STATUS_NOT_FOUND = "not_found"

    // Alert Severities
    const val SEVERITY_INFO = "info"
    const val SEVERITY_WARNING = "warning"
    const val SEVERITY_CRITICAL = "critical"

    // Disclaimers
    const val VERIFICATION_DISCLAIMER =
        "This verification confirms registration in the MediScan database. It does not scientifically certify chemical authenticity."
}
