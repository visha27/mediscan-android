package com.mediscan.data.dto

import com.google.gson.annotations.SerializedName

data class VerifyRequest(
    @SerializedName("code") val code: String,
    @SerializedName("deviceInfo") val deviceInfo: Map<String, String>? = null
)

data class MedicineDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("_id") val mongoId: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("genericName") val genericName: String? = null,
    @SerializedName("composition") val composition: String? = null,
    @SerializedName("manufacturer") val manufacturer: String? = null,
    @SerializedName("category") val category: String? = null,
    @SerializedName("description") val description: String? = null
)

data class BatchDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("_id") val mongoId: String? = null,
    @SerializedName("batchNumber") val batchNumber: String? = null,
    @SerializedName("verificationCode") val verificationCode: String? = null,
    @SerializedName("manufacturingDate") val manufacturingDate: String? = null,
    @SerializedName("expiryDate") val expiryDate: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("scanCount") val scanCount: Int? = null,
    @SerializedName("medicine") val medicine: MedicineDto? = null
)

data class VerificationData(
    @SerializedName("status") val status: String? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("reason") val reason: String? = null,
    @SerializedName("warning") val warning: String? = null,
    @SerializedName("disclaimer") val disclaimer: String? = null,
    @SerializedName("cloneWarning") val cloneWarning: Boolean? = null,
    @SerializedName("batch") val batch: BatchDto? = null,
    @SerializedName("medicine") val medicine: MedicineDto? = null
)

data class VerificationResponse(
    @SerializedName("success") val success: Boolean = true,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: VerificationData? = null,
    @SerializedName("scanId") val scanId: String? = null,
    @SerializedName("scannedAt") val scannedAt: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("reason") val reason: String? = null,
    @SerializedName("warning") val warning: String? = null,
    @SerializedName("disclaimer") val disclaimer: String? = null,
    @SerializedName("batch") val batch: BatchDto? = null,
    @SerializedName("medicine") val medicine: MedicineDto? = null,
    @SerializedName("cloneWarning") val cloneWarning: Boolean? = null,
    @SerializedName("cloneWarningMessage") val cloneWarningMessage: String? = null
)
