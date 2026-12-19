package com.example.lansiacare.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lansiacare.data.model.Jadwal
import com.example.lansiacare.data.model.JadwalRequest
import com.example.lansiacare.data.repository.JadwalRepository
import com.example.lansiacare.data.repository.Resource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class JadwalUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val jadwalList: List<Jadwal> = emptyList(),
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val actionMessage: String? = null,
    val navigateBack: Boolean = false
)

