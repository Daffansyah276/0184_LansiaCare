package com.example.lansiacare.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lansiacare.data.model.Akun
import com.example.lansiacare.data.model.Lansia
import com.example.lansiacare.data.model.LansiaRequest
import com.example.lansiacare.data.model.PemeriksaanRequest
import com.example.lansiacare.data.repository.LansiaRepository
import com.example.lansiacare.data.repository.Resource
import com.example.lansiacare.utils.DateUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

enum class LansiaFilter {
    SEMUA,
    SUDAH_DIPERIKSA,
    BELUM_DIPERIKSA
}

data class LansiaUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val lansiaList: List<Lansia> = emptyList(),
    val selectedLansia: Lansia? = null,
    val keluargaAccounts: List<Akun> = emptyList(),
    val searchQuery: String = "",
    val activeFilter: LansiaFilter = LansiaFilter.SEMUA,
    val errorMessage: String? = null,
    val actionMessage: String? = null,
    val navigateBack: Boolean = false
) {
    val filteredList: List<Lansia>
        get() = when (activeFilter) {
            LansiaFilter.SEMUA -> lansiaList
            LansiaFilter.SUDAH_DIPERIKSA -> lansiaList.filter {
                it.tensiSistolik != null && it.tensiDiastolik != null && it.gulaDarah != null
            }
            LansiaFilter.BELUM_DIPERIKSA -> lansiaList.filter {
                it.tensiSistolik == null || it.tensiDiastolik == null || it.gulaDarah == null
            }
        }
}

class LansiaViewModel(private val repository: LansiaRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(LansiaUiState())
    val uiState: StateFlow<LansiaUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun loadKeluargaAccounts() {
        viewModelScope.launch {
            when (val result = repository.getKeluargaAccounts()) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(keluargaAccounts = result.data)
                }
                else -> Unit
            }
        }
    }

    fun loadLansia(search: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when (val result = repository.getAllLansia(search)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        lansiaList = result.data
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
            loadLansia(query)
        }
    }

    fun setFilter(filter: LansiaFilter) {
        _uiState.value = _uiState.value.copy(activeFilter = filter)
    }

    fun loadLansiaDetail(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when (val result = repository.getLansiaById(id)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        selectedLansia = result.data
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

    fun clearSelectedLansia() {
        _uiState.value = _uiState.value.copy(selectedLansia = null)
    }

    fun saveLansia(
        editingId: Int?,
        nik: String,
        namaLengkap: String,
        tanggalLahir: String,
        jenisKelamin: String,
        alamat: String,
        tensiSistolikText: String,
        tensiDiastolikText: String,
        gulaDarahText: String,
        idAkun: Int? = null
    ) {
        val cleanNik = nik.trim()
        val cleanNama = namaLengkap.trim()
        val cleanTgl = tanggalLahir.trim()
        val cleanAlamat = alamat.trim()

        if (!cleanNik.matches(Regex("^\\d{16}$"))) {
            _uiState.value = _uiState.value.copy(errorMessage = "NIK harus terdiri dari tepat 16 digit angka.")
            return
        }
        if (cleanNama.isEmpty() || cleanTgl.isEmpty() || cleanAlamat.isEmpty()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Nama lengkap, tanggal lahir, dan alamat wajib diisi.")
            return
        }
        if (cleanNama.any { it.isDigit() }) {
            _uiState.value = _uiState.value.copy(errorMessage = "Nama lengkap tidak boleh mengandung angka.")
            return
        }
        if (!cleanTgl.matches(Regex("^\\d{4}-\\d{2}-\\d{2}$"))) {
            _uiState.value = _uiState.value.copy(errorMessage = "Format tanggal lahir harus YYYY-MM-DD.")
            return
        }
        val parsedBirthDate = try {
            LocalDate.parse(cleanTgl, DateTimeFormatter.ISO_LOCAL_DATE)
        } catch (_: Exception) {
            _uiState.value = _uiState.value.copy(errorMessage = "Tanggal lahir tidak valid.")
            return
        }
        if (parsedBirthDate.year !in 1920..1985) {
            _uiState.value = _uiState.value.copy(errorMessage = "Tahun lahir peserta lansia harus antara 1920 hingga 1985.")
            return
        }

        val sistolik = parseVitalInt(tensiSistolikText, "Tekanan darah sistolik", 40, 300) ?: return
        val diastolik = parseVitalInt(tensiDiastolikText, "Tekanan darah diastolik", 20, 200) ?: return
        val gula = parseVitalInt(gulaDarahText, "Kadar gula darah", 20, 1000) ?: return

        val hasVital = sistolik.value != null || diastolik.value != null || gula.value != null
        val request = LansiaRequest(
            nik = cleanNik,
            namaLengkap = cleanNama,
            tanggalLahir = cleanTgl,
            jenisKelamin = jenisKelamin,
            alamat = cleanAlamat,
            tensiSistolik = sistolik.value,
            tensiDiastolik = diastolik.value,
            gulaDarah = gula.value,
            tanggalPeriksa = if (hasVital) DateUtils.todayIso() else null,
            idAkun = idAkun
        )

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSubmitting = true, errorMessage = null)
            val result = if (editingId == null) {
                repository.createLansia(request)
            } else {
                repository.updateLansia(editingId, request)
            }
            when (result) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        selectedLansia = result.data,
                        actionMessage = result.message,
                        navigateBack = true
                    )
                    loadLansia()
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

    fun updatePemeriksaanVital(
        lansiaId: Int,
        sistolikText: String,
        diastolikText: String,
        gulaText: String
    ) {
        val sis = sistolikText.trim().toIntOrNull()
        val dia = diastolikText.trim().toIntOrNull()
        val gula = gulaText.trim().toIntOrNull()

        when {
            sis == null || sis !in 40..300 -> {
                _uiState.value = _uiState.value.copy(errorMessage = "Tensi sistolik harus bilangan bulat 40–300 mmHg.")
                return
            }
            dia == null || dia !in 20..200 -> {
                _uiState.value = _uiState.value.copy(errorMessage = "Tensi diastolik harus bilangan bulat 20–200 mmHg.")
                return
            }
            gula == null || gula !in 20..1000 -> {
                _uiState.value = _uiState.value.copy(errorMessage = "Kadar gula darah harus bilangan bulat 20–1000 mg/dL.")
                return
            }
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSubmitting = true, errorMessage = null)
            val request = PemeriksaanRequest(
                tensiSistolik = sis,
                tensiDiastolik = dia,
                gulaDarah = gula,
                tanggalPeriksa = DateUtils.todayIso()
            )
            when (val result = repository.updatePemeriksaanVital(lansiaId, request)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        selectedLansia = result.data,
                        actionMessage = result.message
                    )
                    loadLansia()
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

    fun deleteLansia(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSubmitting = true, errorMessage = null)
            when (val result = repository.deleteLansia(id)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        selectedLansia = null,
                        actionMessage = result.message,
                        navigateBack = true
                    )
                    loadLansia()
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

    private data class OptionalInt(val value: Int?)

    private fun parseVitalInt(text: String, label: String, min: Int, max: Int): OptionalInt? {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return OptionalInt(null)
        val parsed = trimmed.toIntOrNull()
        if (parsed == null || parsed <= 0 || parsed !in min..max) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "$label harus berupa bilangan bulat positif ($min–$max)."
            )
            return null
        }
        return OptionalInt(parsed)
    }
}
