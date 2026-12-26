package com.mediscan.data.dto

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class RegisterRequest(
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class UserDto(
    @SerializedName("id") val id: String?,
    @SerializedName("name") val name: String?,
    @SerializedName("email") val email: String?,
    @SerializedName("role") val role: String?
)

data class AuthData(
    @SerializedName("token") val token: String?,
    @SerializedName("user") val user: UserDto?
)

data class AuthResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String?,
    @SerializedName("token") val token: String? = null,
    @SerializedName("user") val user: UserDto? = null,
    @SerializedName("data") val data: AuthData? = null
)

data class MeResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("user") val user: UserDto? = null,
    @SerializedName("data") val data: UserDto? = null
)
