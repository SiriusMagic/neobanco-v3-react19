package com.zirakusa.neobanco.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AuthState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isLoggedIn: Boolean = false,
    val userName: String? = null
)

class AuthViewModel : ViewModel() {
    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    fun updateEmail(email: String) {
        _state.value = _state.value.copy(email = email)
    }

    fun updatePassword(password: String) {
        _state.value = _state.value.copy(password = password)
    }

    fun login(email: String, password: String) {
        _state.value = _state.value.copy(isLoading = true, error = null)
        // TODO: Call authRepository.login()
        _state.value = _state.value.copy(
            isLoading = false,
            isLoggedIn = true,
            userName = email.split("@")[0]
        )
    }

    fun signup(email: String, password: String) {
        _state.value = _state.value.copy(isLoading = true, error = null)
        // TODO: Call authRepository.signup()
        _state.value = _state.value.copy(
            isLoading = false,
            isLoggedIn = true,
            userName = email.split("@")[0]
        )
    }

    fun logout() {
        _state.value = AuthState()
        // TODO: Call authRepository.logout()
    }

    fun getCurrentUser() {
        // TODO: Call authRepository.getCurrentUser()
    }
}
