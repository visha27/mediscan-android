package com.mediscan.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.mediscan.data.api.RetrofitClient
import com.mediscan.data.repository.*
import com.mediscan.ui.alerts.AlertsViewModel
import com.mediscan.ui.auth.AuthViewModel
import com.mediscan.ui.history.HistoryViewModel
import com.mediscan.ui.report.ReportViewModel

class ViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val appContext = context.applicationContext
        val apiService = RetrofitClient.getApiService(appContext)
        val tokenManager = RetrofitClient.getTokenManager(appContext)

        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                val repository = AuthRepository(apiService, tokenManager)
                AuthViewModel(repository) as T
            }
            modelClass.isAssignableFrom(VerificationViewModel::class.java) -> {
                val repository = VerificationRepository(apiService)
                VerificationViewModel(repository) as T
            }
            modelClass.isAssignableFrom(HistoryViewModel::class.java) -> {
                val repository = ScanRepository(apiService)
                HistoryViewModel(repository) as T
            }
            modelClass.isAssignableFrom(ReportViewModel::class.java) -> {
                val repository = ReportRepository(apiService)
                ReportViewModel(repository) as T
            }
            modelClass.isAssignableFrom(AlertsViewModel::class.java) -> {
                val repository = AlertRepository(apiService)
                AlertsViewModel(repository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
