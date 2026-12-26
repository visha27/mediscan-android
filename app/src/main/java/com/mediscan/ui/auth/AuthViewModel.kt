package com.mediscan.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mediscan.data.dto.AuthResponse
import com.mediscan.data.dto.UserDto
import com.mediscan.data.repository.AuthRepository
import com.mediscan.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AuthSessionState {
    data object Loading : AuthSessionState
    data object Unauthenticated : AuthSessionState
    data class Authenticated(val token: String) : AuthSessionState
}

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {
    val currentUser: StateFlow<UserDto?> = authRepository.currentUser
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val authToken: StateFlow<String?> = authRepository.authToken
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val sessionState: StateFlow<AuthSessionState> = authRepository.authToken
        .map { token ->
            if (!token.isNullOrBlank()) AuthSessionState.Authenticated(token)
            else AuthSessionState.Unauthenticated
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, AuthSessionState.Loading)

    private val _loginState = MutableStateFlow<Resource<AuthResponse>>(Resource.Idle)
    val loginState: StateFlow<Resource<AuthResponse>> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow<Resource<AuthResponse>>(Resource.Idle)
    val registerState: StateFlow<Resource<AuthResponse>> = _registerState.asStateFlow()

    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _loginState.value = Resource.Error("Please enter both email and password")
            return
        }
        viewModelScope.launch {
            _loginState.value = Resource.Loading
            _loginState.value = authRepository.login(email, pass)
        }
    }

    fun register(name: String, email: String, pass: String) {
        if (name.isBlank() || email.isBlank() || pass.isBlank()) {
            _registerState.value = Resource.Error("Please fill in all registration fields")
            return
        }
        viewModelScope.launch {
            _registerState.value = Resource.Loading
            _registerState.value = authRepository.register(name, email, pass)
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _loginState.value = Resource.Idle
            _registerState.value = Resource.Idle
        }
    }

    fun resetStates() {
        _loginState.value = Resource.Idle
        _registerState.value = Resource.Idle
    }
}
