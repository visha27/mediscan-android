package com.mediscan.data.repository

import com.mediscan.data.api.ApiService
import com.mediscan.data.dto.ScanHistoryResponse
import com.mediscan.utils.Resource
import org.json.JSONObject

class ScanRepository(private val apiService: ApiService) {
    suspend fun getScanHistory(page: Int = 1, limit: Int = 20): Resource<ScanHistoryResponse> {
        return try {
            val response = apiService.getScanHistory(page, limit)
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!)
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string())
                Resource.Error(errorMsg)
            }
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to fetch scan history", e)
        }
    }

    private fun parseErrorMessage(errorBody: String?): String {
        return try {
            if (!errorBody.isNullOrBlank()) {
                val json = JSONObject(errorBody)
                json.optString("message", "Failed to retrieve history")
            } else {
                "Unknown error"
            }
        } catch (e: Exception) {
            "Server error"
        }
    }
}
