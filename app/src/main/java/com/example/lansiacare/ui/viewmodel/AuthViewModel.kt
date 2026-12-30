package com.example.lansiacare.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lansiacare.data.local.UserSession
import com.example.lansiacare.data.repository.AuthRepository
import com.example.lansiacare.data.repository.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isLoginSuccess: Boolean = false,
    val isRegisterSuccess: Boolean = false
)

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

    val sessionState: StateFlow<UserSession?> = authRepository.sessionFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState(errorMessage = "Email dan kata sandi wajib diisi.")
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            _uiState.value = AuthUiState(errorMessage = "Format alamat email tidak valid.")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            when (val result = authRepository.login(cleanEmail, password)) {
                is Resource.Success -> {
                    _uiState.value = AuthUiState(
                        isLoading = false,
                        successMessage = result.message,
                        isLoginSuccess = true
                    )
                }
                is Resource.Error -> {
                    _uiState.value = AuthUiState(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun register(
        namaLengkap: String,
        username: String,
        password: String,
        confirmPassword: String,
        role: String
    ) {
        when {
            namaLengkap.isBlank() || username.isBlank() || password.isBlank() -> {
                _uiState.value = AuthUiState(errorMessage = "Semua kolom wajib harus diisi.")
                return
            }
            namaLengkap.any { it.isDigit() } -> {
                _uiState.value = AuthUiState(errorMessage = "Nama lengkap tidak boleh mengandung angka.")
                return
            }
            !android.util.Patterns.EMAIL_ADDRESS.matcher(username.trim()).matches() -> {
                _uiState.value = AuthUiState(errorMessage = "Format alamat email tidak valid.")
                return
            }
            password.length < 6 -> {
                _uiState.value = AuthUiState(errorMessage = "Kata sandi minimal 6 karakter.")
                return
            }
            password != confirmPassword -> {
                _uiState.value = AuthUiState(errorMessage = "Konfirmasi kata sandi tidak cocok.")
                return
            }
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            when (val result = authRepository.register(namaLengkap, username, password, role)) {
                is Resource.Success -> {
                    _uiState.value = AuthUiState(
                        isLoading = false,
                        successMessage = result.message ?: "Registrasi berhasil! Silakan masuk.",
                        isRegisterSuccess = true
                    )
                }
                is Resource.Error -> {
                    _uiState.value = AuthUiState(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null,
            isLoginSuccess = false,
            isRegisterSuccess = false
        )
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.value = AuthUiState()
        }
    }
}
