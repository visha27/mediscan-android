package com.mediscan.data.repository

import com.mediscan.data.api.ApiService
import com.mediscan.data.dto.AlertsResponse
import com.mediscan.utils.Resource
import org.json.JSONObject

class AlertRepository(private val apiService: ApiService) {
    suspend fun getAlerts(): Resource<AlertsResponse> {
        return try {
            val response = apiService.getAlerts()
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!)
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string())
                Resource.Error(errorMsg)
            }
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to fetch alerts", e)
        }
    }

    private fun parseErrorMessage(errorBody: String?): String {
        return try {
            if (!errorBody.isNullOrBlank()) {
                val json = JSONObject(errorBody)
                json.optString("message", "Failed to fetch alerts")
            } else {
                "Unknown error"
            }
        } catch (e: Exception) {
            "Server error"
        }
    }
}
