package com.mediscan.data.dto

import com.google.gson.annotations.SerializedName

data class ReportDto(
    @SerializedName("_id") val id: String,
    @SerializedName("medicineName") val medicineName: String,
    @SerializedName("batchNumber") val batchNumber: String? = null,
    @SerializedName("storeName") val storeName: String,
    @SerializedName("description") val description: String,
    @SerializedName("imageUrl") val imageUrl: String? = null,
    @SerializedName("status") val status: String,
    @SerializedName("adminNotes") val adminNotes: String? = null,
    @SerializedName("createdAt") val createdAt: String
)

data class ReportResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String?,
    @SerializedName("report") val report: ReportDto?
)

data class MyReportsResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data") val data: List<ReportDto>?,
    @SerializedName("pagination") val pagination: PaginationDto?
)
