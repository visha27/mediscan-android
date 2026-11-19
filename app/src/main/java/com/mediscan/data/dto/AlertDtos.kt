package com.mediscan.data.dto

import com.google.gson.annotations.SerializedName

data class AlertCreator(
    @SerializedName("name") val name: String?,
    @SerializedName("email") val email: String?
)

data class AlertDto(
    @SerializedName("_id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("message") val message: String,
    @SerializedName("severity") val severity: String,
    @SerializedName("isActive") val isActive: Boolean,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("createdBy") val createdBy: AlertCreator? = null
)

data class AlertsResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data") val data: List<AlertDto>?
)
