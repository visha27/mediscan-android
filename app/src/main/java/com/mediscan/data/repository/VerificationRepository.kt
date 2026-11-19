package com.mediscan.data.repository

import com.mediscan.data.api.ApiService
import com.mediscan.data.dto.VerificationResponse
import com.mediscan.data.dto.VerifyRequest
import com.mediscan.utils.Resource
import org.json.JSONObject

class VerificationRepository(private val apiService: ApiService) {
    suspend fun verifyMedicine(code: String): Resource<VerificationResponse> {
        return try {
            val cleanCode = code.trim().uppercase()
            val response = apiService.verifyMedicine(VerifyRequest(code = cleanCode))
            if (response.isSuccessful && response.body() != null) {
                val raw = response.body()!!
                val result = if (raw.data != null) {
                    VerificationResponse(
                        success = raw.success,
                        status = raw.data.status ?: raw.status,
                        message = raw.data.message ?: raw.message,
                        reason = raw.data.reason ?: raw.reason,
                        warning = raw.data.warning ?: raw.warning,
                        disclaimer = raw.data.disclaimer ?: raw.disclaimer,
                        cloneWarning = raw.data.cloneWarning ?: raw.cloneWarning,
                        cloneWarningMessage = if (raw.data.cloneWarning == true) {
                            "High scan count detected: This code has been scanned more than 1,000 times, suggesting potential replication or cloning."
                        } else null,
                        batch = raw.data.batch ?: raw.batch,
                        medicine = raw.data.medicine ?: raw.medicine
                    )
                } else {
                    raw
                }
                Resource.Success(result)
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string())
                Resource.Error(errorMsg)
            }
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Error verifying code", e)
        }
    }

    private fun parseErrorMessage(errorBody: String?): String {
        return try {
            if (!errorBody.isNullOrBlank()) {
                val json = JSONObject(errorBody)
                json.optString("message", "Verification failed")
            } else {
                "Unknown error"
            }
        } catch (e: Exception) {
            "Verification error"
        }
    }
}
