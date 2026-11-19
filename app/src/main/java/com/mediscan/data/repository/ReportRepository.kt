package com.mediscan.data.repository

import com.mediscan.data.api.ApiService
import com.mediscan.data.dto.MyReportsResponse
import com.mediscan.data.dto.ReportResponse
import com.mediscan.utils.Resource
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File

class ReportRepository(private val apiService: ApiService) {
    suspend fun submitReport(
        medicineName: String,
        batchNumber: String?,
        storeName: String,
        description: String,
        imageFile: File?
    ): Resource<ReportResponse> {
        return try {
            val medNamePart = medicineName.toRequestBody("text/plain".toMediaTypeOrNull())
            val batchPart = batchNumber?.toRequestBody("text/plain".toMediaTypeOrNull())
            val storePart = storeName.toRequestBody("text/plain".toMediaTypeOrNull())
            val descPart = description.toRequestBody("text/plain".toMediaTypeOrNull())

            val imagePart = imageFile?.let { file ->
                val requestBody = file.asRequestBody("image/*".toMediaTypeOrNull())
                MultipartBody.Part.createFormData("image", file.name, requestBody)
            }

            val response = apiService.createReport(medNamePart, batchPart, storePart, descPart, imagePart)
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!)
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string())
                Resource.Error(errorMsg)
            }
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to submit report", e)
        }
    }

    suspend fun getMyReports(page: Int = 1, limit: Int = 20): Resource<MyReportsResponse> {
        return try {
            val response = apiService.getMyReports(page, limit)
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!)
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string())
                Resource.Error(errorMsg)
            }
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to fetch reports", e)
        }
    }

    private fun parseErrorMessage(errorBody: String?): String {
        return try {
            if (!errorBody.isNullOrBlank()) {
                val json = JSONObject(errorBody)
                json.optString("message", "Report failed")
            } else {
                "Unknown error"
            }
        } catch (e: Exception) {
            "Server error"
        }
    }
}
