    package com.example.lansiacare.ui.screens

    import androidx.compose.foundation.BorderStroke
    import androidx.compose.foundation.background
    import androidx.compose.foundation.clickable
    import androidx.compose.foundation.layout.Arrangement
    import androidx.compose.foundation.layout.Column
    import androidx.compose.foundation.layout.Row
    import androidx.compose.foundation.layout.Spacer
    import androidx.compose.foundation.layout.fillMaxSize
    import androidx.compose.foundation.layout.fillMaxWidth
    import androidx.compose.foundation.layout.height
    import androidx.compose.foundation.layout.imePadding
    import androidx.compose.foundation.layout.padding
    import androidx.compose.foundation.layout.size
    import androidx.compose.foundation.rememberScrollState
    import androidx.compose.foundation.shape.RoundedCornerShape
    import androidx.compose.foundation.text.KeyboardOptions
    import androidx.compose.foundation.verticalScroll
    import androidx.compose.material.icons.Icons
    import androidx.compose.material.icons.automirrored.rounded.ArrowBack
    import androidx.compose.material.icons.rounded.CalendarMonth
    import androidx.compose.material3.Button
    import androidx.compose.material3.ButtonDefaults
    import androidx.compose.material3.CenterAlignedTopAppBar
    import androidx.compose.material3.CircularProgressIndicator
    import androidx.compose.material3.DatePicker
    import androidx.compose.material3.DatePickerDialog
    import androidx.compose.material3.ExperimentalMaterial3Api
    import androidx.compose.material3.Icon
    import androidx.compose.material3.IconButton
    import androidx.compose.material3.MaterialTheme
    import androidx.compose.material3.OutlinedTextField
    import androidx.compose.material3.OutlinedTextFieldDefaults
    import androidx.compose.material3.Scaffold
    import androidx.compose.material3.Surface
    import androidx.compose.material3.Text
    import androidx.compose.material3.TextButton
    import androidx.compose.material3.TopAppBarDefaults
    import androidx.compose.material3.rememberDatePickerState
    import androidx.compose.runtime.Composable
    import androidx.compose.runtime.LaunchedEffect
    import androidx.compose.runtime.getValue
    import androidx.compose.runtime.mutableStateOf
    import androidx.compose.runtime.remember
    import androidx.compose.runtime.setValue
    import androidx.compose.ui.Alignment
    import androidx.compose.ui.Modifier
    import androidx.compose.ui.draw.clip
    import androidx.compose.ui.graphics.Color
    import androidx.compose.ui.text.font.FontWeight
    import androidx.compose.ui.text.input.KeyboardType
    import androidx.compose.ui.unit.dp
    import androidx.lifecycle.compose.collectAsStateWithLifecycle
    import com.example.lansiacare.ui.components.ErrorBanner
    import com.example.lansiacare.ui.theme.BackgroundLight
    import com.example.lansiacare.ui.theme.CareBlue
    import com.example.lansiacare.ui.theme.CareBlueSoft
    import com.example.lansiacare.ui.theme.CareBorder
    import com.example.lansiacare.ui.theme.SurfaceWhite
    import com.example.lansiacare.ui.theme.TextMuted
    import com.example.lansiacare.ui.theme.TextPrimary
    import com.example.lansiacare.ui.theme.TextSecondary
    import com.example.lansiacare.ui.viewmodel.LansiaViewModel
    import java.time.Instant
    import java.time.ZoneId
    import java.time.format.DateTimeFormatter
    import androidx.compose.ui.text.style.TextAlign

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun LansiaFormScreen(
        editingId: Int?,
        viewModel: LansiaViewModel,
        onBack: () -> Unit
    ) {
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        val isEdit = editingId != null

        var nik by remember { mutableStateOf("") }
        var namaLengkap by remember { mutableStateOf("") }
        var tanggalLahir by remember { mutableStateOf("") }
        var jenisKelamin by remember { mutableStateOf("Laki-laki") }
        var alamat by remember { mutableStateOf("") }
        var tensiSistolik by remember { mutableStateOf("") }
        var tensiDiastolik by remember { mutableStateOf("") }
        var gulaDarah by remember { mutableStateOf("") }
        var showDatePicker by remember { mutableStateOf(false) }

        LaunchedEffect(editingId) {
            if (editingId != null) {
                val existing = uiState.lansiaList.find { it.idLansia == editingId }
                    ?: uiState.selectedLansia?.takeIf { it.idLansia == editingId }
                if (existing != null) {
                    nik = existing.nik
                    namaLengkap = existing.namaLengkap
                    tanggalLahir = existing.tanggalLahir.take(10)
                    jenisKelamin = existing.jenisKelamin
                    alamat = existing.alamat
                    tensiSistolik = existing.tensiSistolik?.toString() ?: ""
                    tensiDiastolik = existing.tensiDiastolik?.toString() ?: ""
                    gulaDarah = existing.gulaDarah?.toString() ?: ""
                } else {
                    viewModel.loadLansiaDetail(editingId)
                }
            }
        }

        LaunchedEffect(uiState.selectedLansia) {
            if (editingId != null && uiState.selectedLansia?.idLansia == editingId && namaLengkap.isEmpty()) {
                val existing = uiState.selectedLansia!!
                nik = existing.nik
                namaLengkap = existing.namaLengkap
                tanggalLahir = existing.tanggalLahir.take(10)
                jenisKelamin = existing.jenisKelamin
                alamat = existing.alamat
                tensiSistolik = existing.tensiSistolik?.toString() ?: ""
                tensiDiastolik = existing.tensiDiastolik?.toString() ?: ""
                gulaDarah = existing.gulaDarah?.toString() ?: ""
            }
        }

        LaunchedEffect(uiState.navigateBack) {
            if (uiState.navigateBack) {
                viewModel.consumeMessages()
                onBack()
            }
        }

        if (showDatePicker) {
            val datePickerState = rememberDatePickerState()
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            datePickerState.selectedDateMillis?.let { millis ->
                                val localDate = Instant.ofEpochMilli(millis)
                                    .atZone(ZoneId.systemDefault())
                                    .toLocalDate()
                                tanggalLahir = localDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                            }
                            showDatePicker = false
                        }
                    ) {
                        Text("Pilih", color = CareBlue, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) {
                        Text("Batal", color = TextSecondary)
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }

        Scaffold(
            containerColor = BackgroundLight,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = if (isEdit) "Ubah Data Lansia" else "Tambah Peserta Lansia",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Kembali",
                                tint = TextPrimary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
                )
            }
        ) 

    }
