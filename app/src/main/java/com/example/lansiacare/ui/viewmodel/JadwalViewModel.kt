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
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class JadwalUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val jadwalList: List<Jadwal> = emptyList(),
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val actionMessage: String? = null,
    val navigateBack: Boolean = false
)

class JadwalViewModel(private val repository: JadwalRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(JadwalUiState())
    val uiState: StateFlow<JadwalUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun loadJadwal(search: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when (val result = repository.getAllJadwal(search)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        jadwalList = result.data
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

    fun onSearchQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(350)
            loadJadwal(query)
        }
    }

    fun saveJadwal(
        editingId: Int?,
        namaKegiatan: String,
        tanggal: String,
        waktu: String,
        lokasi: String,
        keterangan: String
    ) {
        val cleanNama = namaKegiatan.trim()
        val cleanTanggal = tanggal.trim()
        val cleanWaktu = waktu.trim()
        val cleanLokasi = lokasi.trim()
        val cleanKet = keterangan.trim().takeIf { it.isNotEmpty() }

        when {
            cleanNama.isEmpty() || cleanTanggal.isEmpty() || cleanWaktu.isEmpty() || cleanLokasi.isEmpty() -> {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Nama kegiatan, tanggal, waktu, dan lokasi wajib diisi."
                )
                return
            }
            !cleanTanggal.matches(Regex("^\\d{4}-\\d{2}-\\d{2}$")) -> {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Format tanggal harus YYYY-MM-DD."
                )
                return
            }
        }

        val parsedDate = try {
            LocalDate.parse(cleanTanggal, DateTimeFormatter.ISO_LOCAL_DATE)
        } catch (_: Exception) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Tanggal pelaksanaan tidak valid."
            )
            return
        }
        val today = LocalDate.now()
        val maxDate = today.plusYears(5)
        if (parsedDate.isBefore(today)) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Tanggal pelaksanaan tidak boleh di masa lalu."
            )
            return
        }
        if (parsedDate.isAfter(maxDate)) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Tanggal pelaksanaan maksimal 5 tahun ke depan."
            )
            return
        }

        val request = JadwalRequest(
            namaKegiatan = cleanNama,
            tanggal = cleanTanggal,
            waktu = cleanWaktu,
            lokasi = cleanLokasi,
            keterangan = cleanKet
        )

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSubmitting = true, errorMessage = null)
            val result = if (editingId == null) {
                repository.createJadwal(request)
            } else {
                repository.updateJadwal(editingId, request)
            }
            when (result) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        actionMessage = result.message,
                        navigateBack = true
                    )
                    loadJadwal()
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        errorMessage = result.message
                    )
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun deleteJadwal(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSubmitting = true, errorMessage = null)
            when (val result = repository.deleteJadwal(id)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        actionMessage = result.message
                    )
                    loadJadwal()
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        errorMessage = result.message
                    )
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun consumeMessages() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            actionMessage = null,
            navigateBack = false
        )
    }
}
