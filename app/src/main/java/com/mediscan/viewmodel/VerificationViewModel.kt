package com.mediscan.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mediscan.data.dto.VerificationResponse
import com.mediscan.data.repository.VerificationRepository
import com.mediscan.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class VerificationViewModel(private val repository: VerificationRepository) : ViewModel() {
    private val _verificationState = MutableStateFlow<Resource<VerificationResponse>>(Resource.Idle)
    val verificationState: StateFlow<Resource<VerificationResponse>> = _verificationState.asStateFlow()

    fun verifyCode(code: String) {
        if (code.isBlank()) {
            _verificationState.value = Resource.Error("Please enter or scan a code")
            return
        }
        viewModelScope.launch {
            _verificationState.value = Resource.Loading
            _verificationState.value = repository.verifyMedicine(code)
        }
    }

    fun resetState() {
        _verificationState.value = Resource.Idle
    }
}
