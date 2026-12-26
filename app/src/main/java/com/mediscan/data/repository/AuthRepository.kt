package com.mediscan.data.repository

import com.mediscan.data.api.ApiService
import com.mediscan.data.datastore.TokenManager
import com.mediscan.data.dto.*
import com.mediscan.utils.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import org.json.JSONObject

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    val authToken: Flow<String?> = tokenManager.authToken
    val currentUser: Flow<UserDto?> = tokenManager.currentUser

    suspend fun login(email: String, pass: String): Resource<AuthResponse> {
        return try {
            val response = apiService.login(LoginRequest(email.trim(), pass))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                val resolvedToken = body.token ?: body.data?.token
                val resolvedUser = body.user ?: body.data?.user
                if (body.success && !resolvedToken.isNullOrBlank()) {
                    tokenManager.saveAuthData(resolvedToken, resolvedUser)
                }
                Resource.Success(body)
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string())
                Resource.Error(errorMsg)
            }
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Network error during login", e)
        }
    }

    suspend fun register(name: String, email: String, pass: String): Resource<AuthResponse> {
        return try {
            val response = apiService.register(RegisterRequest(name.trim(), email.trim(), pass))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                val resolvedToken = body.token ?: body.data?.token
                val resolvedUser = body.user ?: body.data?.user
                if (body.success && !resolvedToken.isNullOrBlank()) {
                    tokenManager.saveAuthData(resolvedToken, resolvedUser)
                }
                Resource.Success(body)
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string())
                Resource.Error(errorMsg)
            }
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Network error during registration", e)
        }
    }

    suspend fun checkSession(): Boolean {
        val token = tokenManager.authToken.firstOrNull()
        if (token.isNullOrBlank()) return false
        return try {
            val response = apiService.getMe()
            if (response.isSuccessful && response.body()?.success == true) {
                val resolvedUser = response.body()?.user ?: response.body()?.data
                resolvedUser?.let { tokenManager.saveAuthData(token, it) }
                true
            } else {
                false
            }
        } catch (e: Exception) {
            true
        }
    }

    suspend fun logout() {
        tokenManager.clearAuthData()
    }

    private fun parseErrorMessage(errorBody: String?): String {
        return try {
            if (!errorBody.isNullOrBlank()) {
                val json = JSONObject(errorBody)
                json.optString("message", "Request failed")
            } else {
                "Unknown server error"
            }
        } catch (e: Exception) {
            "Request failed"
        }
    }
}
