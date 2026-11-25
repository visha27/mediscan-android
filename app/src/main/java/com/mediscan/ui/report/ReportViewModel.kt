package com.mediscan.ui.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mediscan.data.dto.MyReportsResponse
import com.mediscan.data.dto.ReportResponse
import com.mediscan.data.repository.ReportRepository
import com.mediscan.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

class ReportViewModel(private val repository: ReportRepository) : ViewModel() {
    private val _submissionState = MutableStateFlow<Resource<ReportResponse>>(Resource.Idle)
    val submissionState: StateFlow<Resource<ReportResponse>> = _submissionState.asStateFlow()

    private val _myReportsState = MutableStateFlow<Resource<MyReportsResponse>>(Resource.Idle)
    val myReportsState: StateFlow<Resource<MyReportsResponse>> = _myReportsState.asStateFlow()

    fun submitReport(
        medName: String,
        batchNumber: String?,
        storeName: String,
        desc: String,
        imageFile: File?
    ) {
        if (medName.isBlank() || storeName.isBlank() || desc.isBlank()) {
            _submissionState.value = Resource.Error("Medicine name, store name, and description are required")
            return
        }
        viewModelScope.launch {
            _submissionState.value = Resource.Loading
            _submissionState.value = repository.submitReport(medName, batchNumber, storeName, desc, imageFile)
        }
    }

    fun loadMyReports() {
        viewModelScope.launch {
            _myReportsState.value = Resource.Loading
            _myReportsState.value = repository.getMyReports(page = 1, limit = 50)
        }
    }

    fun resetSubmission() {
        _submissionState.value = Resource.Idle
    }
}
