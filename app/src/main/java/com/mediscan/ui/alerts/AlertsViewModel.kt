package com.mediscan.ui.alerts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mediscan.data.dto.AlertsResponse
import com.mediscan.data.repository.AlertRepository
import com.mediscan.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AlertsViewModel(private val repository: AlertRepository) : ViewModel() {
    private val _alertsState = MutableStateFlow<Resource<AlertsResponse>>(Resource.Loading)
    val alertsState: StateFlow<Resource<AlertsResponse>> = _alertsState.asStateFlow()

    init {
        loadAlerts()
    }

    fun loadAlerts() {
        viewModelScope.launch {
            _alertsState.value = Resource.Loading
            _alertsState.value = repository.getAlerts()
        }
    }
}
