package com.mediscan.data.dto

import com.google.gson.annotations.SerializedName

data class ScanHistoryItem(
    @SerializedName("_id") val id: String,
    @SerializedName("scannedCode") val scannedCode: String,
    @SerializedName("result") val result: String,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("batch") val batch: BatchDto? = null
)

data class PaginationDto(
    @SerializedName("total") val total: Int,
    @SerializedName("page") val page: Int,
    @SerializedName("limit") val limit: Int,
    @SerializedName("totalPages") val totalPages: Int
)

data class ScanHistoryResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data") val data: List<ScanHistoryItem>?,
    @SerializedName("pagination") val pagination: PaginationDto?
)
