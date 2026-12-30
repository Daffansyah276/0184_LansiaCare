package com.example.lansiacare.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bloodtype
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Elderly
import androidx.compose.material.icons.rounded.ElderlyWoman
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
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
import com.example.lansiacare.ui.components.ConfirmDeleteDialog
import com.example.lansiacare.ui.components.ErrorBanner
import com.example.lansiacare.ui.components.LoadingStateView
import com.example.lansiacare.ui.components.VitalOverviewCard
import com.example.lansiacare.ui.theme.BackgroundLight
import com.example.lansiacare.ui.theme.CareBlue
import com.example.lansiacare.ui.theme.CareBlueSoft
import com.example.lansiacare.ui.theme.CareBorder
import com.example.lansiacare.ui.theme.StatusHigh
import com.example.lansiacare.ui.theme.SurfaceWhite
import com.example.lansiacare.ui.theme.TextPrimary
import com.example.lansiacare.ui.theme.TextSecondary
import com.example.lansiacare.ui.viewmodel.LansiaViewModel
import com.example.lansiacare.utils.DateUtils
import com.example.lansiacare.utils.HealthStatusUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LansiaDetailScreen(
    lansiaId: Int,
    isPetugas: Boolean,
    viewModel: LansiaViewModel,
    onBack: () -> Unit,
    onEditBiodata: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showDeleteDialog by remember { mutableStateOf(false) }
    var showVitalDialog by remember { mutableStateOf(false) }

    LaunchedEffect(lansiaId) {
        viewModel.loadLansiaDetail(lansiaId)
    }

    LaunchedEffect(uiState.actionMessage, uiState.navigateBack) {
        if (!uiState.actionMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(uiState.actionMessage!!)
            val shouldNavigateBack = uiState.navigateBack
            viewModel.consumeMessages()
            if (shouldNavigateBack) {
                onBack()
            }
        }
    }

    val lansia = uiState.selectedLansia

    if (showDeleteDialog && lansia != null) {
        ConfirmDeleteDialog(
            title = "Hapus Data Lansia?",
            message = "Data peserta \"${lansia.namaLengkap}\" (NIK ${lansia.nik}) akan dihapus permanen.",
            isLoading = uiState.isSubmitting,
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteLansia(lansia.idLansia)
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    if (showVitalDialog && lansia != null) {
        VitalExamDialog(
            initialSistolik = lansia.tensiSistolik?.toString() ?: "",
            initialDiastolik = lansia.tensiDiastolik?.toString() ?: "",
            initialGula = lansia.gulaDarah?.toString() ?: "",
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showVitalDialog = false },
            onSave = { sis, dia, gula ->
                viewModel.updatePemeriksaanVital(lansia.idLansia, sis, dia, gula)
                showVitalDialog = false
            }
        )
    }

    Scaffold(
        containerColor = BackgroundLight,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Detail Peserta Lansia",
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
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoading && lansia == null -> {
                    LoadingStateView("Memuat detail peserta...")
                }
                lansia == null -> {
                    Column(modifier = Modifier.padding(20.dp)) {
                        ErrorBanner(
                            message = uiState.errorMessage ?: "Data peserta tidak ditemukan.",
                            onRetry = { viewModel.loadLansiaDetail(lansiaId) }
                        )
                    }
                }
                else -> {
                    val age = DateUtils.calculateAge(lansia.tanggalLahir)
                    val bpIndicator = HealthStatusUtils.classifyBloodPressure(
                        lansia.tensiSistolik,
                        lansia.tensiDiastolik
                    )
                    val sugarIndicator = HealthStatusUtils.classifyBloodSugar(lansia.gulaDarah)
                    val isFemale = lansia.jenisKelamin.equals("Perempuan", ignoreCase = true)

                    LazyColumn(
                        contentPadding = PaddingValues(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (!uiState.errorMessage.isNullOrBlank()) {
                            item {
                                ErrorBanner(message = uiState.errorMessage!!)
                            }
                        }

                        // Profile Header Card
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                color = SurfaceWhite,
                                border = BorderStroke(1.dp, CareBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(18.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(CircleShape)
                                            .background(CareBlueSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isFemale) Icons.Rounded.ElderlyWoman else Icons.Rounded.Elderly,
                                            contentDescription = lansia.jenisKelamin,
                                            tint = CareBlue,
                                            modifier = Modifier.size(36.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(14.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = lansia.namaLengkap,
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "${lansia.jenisKelamin} • ${age ?: "-"} tahun",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextSecondary
                                        )
                                        Text(
                                            text = "NIK: ${lansia.nik}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = CareBlue,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }

                        // Health Overview (CareSync style)
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Ringkasan Kesehatan Vital",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = if (!lansia.tanggalPeriksa.isNullOrBlank()) {
                                            "Periksa: ${DateUtils.formatToDisplay(lansia.tanggalPeriksa)}"
                                        } else {
                                            "Belum pernah diperiksa"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextSecondary
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    val bpValue = if (lansia.tensiSistolik != null && lansia.tensiDiastolik != null) {
                                        "${lansia.tensiSistolik}/${lansia.tensiDiastolik}"
                                    } else {
                                        "-"
                                    }
                                    val sugarValue = lansia.gulaDarah?.toString() ?: "-"

                                    VitalOverviewCard(
                                        title = "Tekanan Darah",
                                        valueText = bpValue,
                                        unitText = "mmHg",
                                        icon = Icons.Rounded.Favorite,
                                        indicator = bpIndicator,
                                        modifier = Modifier.weight(1f)
                                    )

                                    VitalOverviewCard(
                                        title = "Gula Darah",
                                        valueText = sugarValue,
                                        unitText = "mg/dL",
                                        icon = Icons.Rounded.Bloodtype,
                                        indicator = sugarIndicator,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        // Non-diagnostic disclaimer (SRS Safety Requirement C)
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = CareBlueSoft,
                                border = BorderStroke(1.dp, CareBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Info,
                                        contentDescription = null,
                                        tint = CareBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Angka di atas merupakan catatan pemantauan rutin Posyandu, bukan diagnosis medis. Konsultasikan ke tenaga kesehatan atau Puskesmas untuk penanganan klinis.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }

                        // Biodata Details
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = SurfaceWhite,
                                border = BorderStroke(1.dp, CareBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "Informasi Biodata",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    HorizontalDivider(color = CareBorder)
                                    BiodataRow(
                                        icon = Icons.Rounded.CalendarToday,
                                        label = "Tanggal Lahir",
                                        value = DateUtils.formatToIndonesianLong(lansia.tanggalLahir)
                                    )
                                    BiodataRow(
                                        icon = Icons.Rounded.Home,
                                        label = "Alamat Tempat Tinggal",
                                        value = lansia.alamat
                                    )
                                }
                            }
                        }

                        // Role-based Actions (Petugas only)
                        if (isPetugas) {
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = { showVitalDialog = true },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = CareBlue)
                                    ) {
                                        Icon(Icons.Rounded.MonitorHeart, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Catat / Perbarui Tensi & Gula",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { onEditBiodata(lansia.idLansia) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp),
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(1.dp, CareBlue)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = null,
                                                tint = CareBlue,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Ubah Biodata", color = CareBlue, fontWeight = FontWeight.SemiBold)
                                        }

                                        OutlinedButton(
                                            onClick = { showDeleteDialog = true },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp),
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(1.dp, StatusHigh)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = null,
                                                tint = StatusHigh,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Hapus", color = StatusHigh, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BiodataRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = CareBlue,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp)
        )
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = TextPrimary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun VitalExamDialog(
    initialSistolik: String,
    initialDiastolik: String,
    initialGula: String,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var sistolik by remember { mutableStateOf(initialSistolik) }
    var diastolik by remember { mutableStateOf(initialDiastolik) }
    var gula by remember { mutableStateOf(initialGula) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = {
            Text(
                text = "Catat Pemeriksaan Vital",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Masukkan hasil pengukuran tensimeter & glukometer terbaru.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                if (localError != null) {
                    Text(
                        text = localError!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = StatusHigh
                    )
                }

                val sisVal = sistolik.toIntOrNull()
                val sisError = sistolik.isNotEmpty() && (sisVal == null || sisVal !in 40..200)
                val diaVal = diastolik.toIntOrNull()
                val diaError = diastolik.isNotEmpty() && (diaVal == null || diaVal !in 20..200)
                val gulaVal = gula.toIntOrNull()
                val gulaError = gula.isNotEmpty() && (gulaVal == null || gulaVal !in 20..200)

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = sistolik,
                        onValueChange = { input ->
                            val digits = input.filter(Char::isDigit)
                            if (digits.length <= 3) sistolik = digits
                        },
                        label = { Text("Sistolik (mmHg)") },
                        placeholder = { Text("120") },
                        isError = sisError,
                        supportingText = {
                            Text(if (sisError) "40–200 mmHg" else "Maks. 200")
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CareBlue,
                            unfocusedBorderColor = CareBorder
                        )
                    )
                    OutlinedTextField(
                        value = diastolik,
                        onValueChange = { input ->
                            val digits = input.filter(Char::isDigit)
                            if (digits.length <= 3) diastolik = digits
                        },
                        label = { Text("Diastolik (mmHg)") },
                        placeholder = { Text("80") },
                        isError = diaError,
                        supportingText = {
                            Text(if (diaError) "20–200 mmHg" else "Maks. 200")
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CareBlue,
                            unfocusedBorderColor = CareBorder
                        )
                    )
                }

                OutlinedTextField(
                    value = gula,
                    onValueChange = { input ->
                        val digits = input.filter(Char::isDigit)
                        if (digits.length <= 3) gula = digits
                    },
                    label = { Text("Kadar Gula Darah (mg/dL)") },
                    placeholder = { Text("Contoh: 110") },
                    isError = gulaError,
                    supportingText = {
                        Text(if (gulaError) "Rentang 20–200 mg/dL (maksimal 200)" else "Maksimal 200 mg/dL")
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CareBlue,
                        unfocusedBorderColor = CareBorder
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val sis = sistolik.toIntOrNull()
                    val dia = diastolik.toIntOrNull()
                    val gul = gula.toIntOrNull()
                    when {
                        sis == null || sis !in 40..200 -> localError = "Sistolik harus 40–200 mmHg."
                        dia == null || dia !in 20..200 -> localError = "Diastolik harus 20–200 mmHg."
                        gul == null || gul !in 20..200 -> localError = "Gula darah harus 20–200 mg/dL."
                        else -> onSave(sistolik, diastolik, gula)
                    }
                },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = CareBlue)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Simpan")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                Text("Batal", color = TextSecondary)
            }
        }
    )
}
