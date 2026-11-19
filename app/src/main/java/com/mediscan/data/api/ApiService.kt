package com.mediscan.data.api

import com.mediscan.data.dto.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @GET("auth/me")
    suspend fun getMe(): Response<MeResponse>

    @POST("verify")
    suspend fun verifyMedicine(@Body request: VerifyRequest): Response<VerificationResponse>

    @GET("scans/history")
    suspend fun getScanHistory(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<ScanHistoryResponse>

    @Multipart
    @POST("reports")
    suspend fun createReport(
        @Part("medicineName") medicineName: RequestBody,
        @Part("batchNumber") batchNumber: RequestBody?,
        @Part("storeName") storeName: RequestBody,
        @Part("description") description: RequestBody,
        @Part image: MultipartBody.Part?
    ): Response<ReportResponse>

    @GET("reports/my-reports")
    suspend fun getMyReports(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<MyReportsResponse>

    @GET("alerts")
    suspend fun getAlerts(): Response<AlertsResponse>
}
