package com.mediscan.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mediscan.data.dto.ScanHistoryResponse
import com.mediscan.data.repository.ScanRepository
import com.mediscan.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HistoryViewModel(private val repository: ScanRepository) : ViewModel() {
    private val _historyState = MutableStateFlow<Resource<ScanHistoryResponse>>(Resource.Loading)
    val historyState: StateFlow<Resource<ScanHistoryResponse>> = _historyState.asStateFlow()

    init {
        loadHistory()
    }

    fun loadHistory() {
        viewModelScope.launch {
            _historyState.value = Resource.Loading
            _historyState.value = repository.getScanHistory(page = 1, limit = 50)
        }
    }
}
