package com.example.lansiacare.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lansiacare.data.model.Akun
import com.example.lansiacare.data.repository.AuthRepository
import com.example.lansiacare.data.repository.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isLoading: Boolean = false,
    val isUpdating: Boolean = false,
    val profile: Akun? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class ProfileViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when (val result = authRepository.getProfile()) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        profile = result.data
                    )
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun updateProfile(namaLengkap: String, username: String, newPassword: String) {
        if (namaLengkap.isBlank() || username.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Nama lengkap dan email wajib diisi.")
            return
        }
        if (namaLengkap.any { it.isDigit() }) {
            _uiState.value = _uiState.value.copy(errorMessage = "Nama lengkap tidak boleh mengandung angka.")
            return
        }
        if (newPassword.isNotBlank() && newPassword.length < 6) {
            _uiState.value = _uiState.value.copy(errorMessage = "Kata sandi baru minimal 6 karakter.")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isUpdating = true, errorMessage = null)
            when (val result = authRepository.updateProfile(namaLengkap, username, newPassword)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isUpdating = false,
                        profile = result.data,
                        successMessage = result.message ?: "Profil akun berhasil diperbarui."
                    )
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isUpdating = false,
                        errorMessage = result.message
                    )
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun consumeMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }
}
