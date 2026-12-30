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
    import androidx.compose.foundation.layout.navigationBarsPadding
    import androidx.compose.foundation.layout.padding
    import androidx.compose.foundation.layout.size
    import androidx.compose.foundation.rememberScrollState
    import androidx.compose.foundation.shape.RoundedCornerShape
    import androidx.compose.foundation.text.KeyboardOptions
    import androidx.compose.foundation.verticalScroll
    import androidx.compose.material.icons.Icons
    import androidx.compose.material.icons.automirrored.rounded.ArrowBack
    import androidx.compose.material.icons.rounded.ArrowDropDown
    import androidx.compose.material.icons.rounded.CalendarMonth
    import androidx.compose.material.icons.rounded.FamilyRestroom
    import androidx.compose.material3.AlertDialog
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
    import androidx.compose.material3.SelectableDates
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
    import java.time.LocalDate
    import java.time.ZoneId
    import java.time.ZoneOffset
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
        var selectedKeluargaId by remember { mutableStateOf<Int?>(null) }
        var showDatePicker by remember { mutableStateOf(false) }
        var showKeluargaDialog by remember { mutableStateOf(false) }

        LaunchedEffect(Unit) {
            viewModel.loadKeluargaAccounts()
        }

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
                    selectedKeluargaId = existing.idAkun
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
                selectedKeluargaId = existing.idAkun
            }
        }

        LaunchedEffect(uiState.navigateBack) {
            if (uiState.navigateBack) {
                viewModel.consumeMessages()
                onBack()
            }
        }

        if (showKeluargaDialog) {
            AlertDialog(
                onDismissRequest = { showKeluargaDialog = false },
                title = {
                    Text(
                        text = "Pilih Akun Keluarga",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    selectedKeluargaId = null
                                    showKeluargaDialog = false
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selectedKeluargaId == null) CareBlueSoft else BackgroundLight,
                            border = BorderStroke(1.dp, if (selectedKeluargaId == null) CareBlue else CareBorder)
                        ) {
                            Text(
                                text = "Tidak ada / Belum ditautkan",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (selectedKeluargaId == null) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedKeluargaId == null) CareBlue else TextPrimary,
                                modifier = Modifier.padding(12.dp)
                            )
                        }

                        if (uiState.keluargaAccounts.isEmpty()) {
                            Text(
                                text = "Belum ada akun Keluarga yang terdaftar.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        } else {
                            uiState.keluargaAccounts.forEach { akun ->
                                val isSelected = selectedKeluargaId == akun.idAkun
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            selectedKeluargaId = akun.idAkun
                                            showKeluargaDialog = false
                                        },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) CareBlueSoft else BackgroundLight,
                                    border = BorderStroke(1.dp, if (isSelected) CareBlue else CareBorder)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = akun.namaLengkap,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                            color = if (isSelected) CareBlue else TextPrimary
                                        )
                                        Text(
                                            text = "@${akun.username}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showKeluargaDialog = false }) {
                        Text("Tutup", color = TextSecondary)
                    }
                }
            )
        }

        if (!uiState.errorMessage.isNullOrBlank()) {
            AlertDialog(
                onDismissRequest = { viewModel.consumeMessages() },
                title = {
                    Text(
                        text = "Periksa Data",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = uiState.errorMessage!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                },
                confirmButton = {
                    TextButton(onClick = { viewModel.consumeMessages() }) {
                        Text("Mengerti", color = CareBlue, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        if (showDatePicker) {
            val defaultDisplayedMillis = remember(tanggalLahir) {
                val parsed = try {
                    if (tanggalLahir.matches(Regex("^\\d{4}-\\d{2}-\\d{2}$"))) {
                        LocalDate.parse(tanggalLahir, DateTimeFormatter.ISO_LOCAL_DATE)
                    } else null
                } catch (_: Exception) {
                    null
                }
                val initialDate = if (parsed != null && parsed.year in 1920..1985) {
                    parsed
                } else {
                    LocalDate.of(1960, 1, 1)
                }
                initialDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
            }
            val datePickerState = rememberDatePickerState(
                initialDisplayedMonthMillis = defaultDisplayedMillis,
                yearRange = 1920..1985,
                selectableDates = object : SelectableDates {
                    override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                        val date = Instant.ofEpochMilli(utcTimeMillis)
                            .atZone(ZoneOffset.UTC)
                            .toLocalDate()
                        return date.year in 1920..1985
                    }

                    override fun isSelectableYear(year: Int): Boolean {
                        return year in 1920..1985
                    }
                }
            )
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
            },
            bottomBar = {
                Surface(
                    color = SurfaceWhite,
                    shadowElevation = 8.dp
                ) {
                    Button(
                        onClick = {
                            viewModel.saveLansia(
                                editingId = editingId,
                                nik = nik,
                                namaLengkap = namaLengkap,
                                tanggalLahir = tanggalLahir,
                                jenisKelamin = jenisKelamin,
                                alamat = alamat,
                                tensiSistolikText = tensiSistolik,
                                tensiDiastolikText = tensiDiastolik,
                                gulaDarahText = gulaDarah,
                                idAkun = selectedKeluargaId
                            )
                        },
                        enabled = !uiState.isSubmitting,
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .imePadding()
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CareBlue)
                    ) {
                        if (uiState.isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Text(
                                text = if (isEdit) "Simpan Perubahan" else "Simpan Peserta Lansia",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (!uiState.errorMessage.isNullOrBlank()) {
                    ErrorBanner(message = uiState.errorMessage!!)
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, CareBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Biodata Peserta",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )

                        OutlinedTextField(
                            value = nik,
                            onValueChange = { if (it.length <= 16) nik = it.filter(Char::isDigit) },
                            label = { Text("NIK (16 digit angka)") },
                            placeholder = { Text("Contoh: 3401010101550001", color = TextMuted) },
                            supportingText = { Text("${nik.length}/16 digit") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CareBlue,
                                unfocusedBorderColor = CareBorder
                            )
                        )

                        OutlinedTextField(
                            value = namaLengkap,
                            onValueChange = { namaLengkap = it.filterNot(Char::isDigit) },
                            label = { Text("Nama Lengkap") },
                            placeholder = { Text("Sesuai KTP", color = TextMuted) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CareBlue,
                                unfocusedBorderColor = CareBorder
                            )
                        )

                        OutlinedTextField(
                            value = tanggalLahir,
                            onValueChange = { tanggalLahir = it },
                            label = { Text("Tanggal Lahir (YYYY-MM-DD)") },
                            placeholder = { Text("Contoh: 1955-08-17", color = TextMuted) },
                            trailingIcon = {
                                IconButton(onClick = { showDatePicker = true }) {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarMonth,
                                        contentDescription = "Pilih tanggal",
                                        tint = CareBlue
                                    )
                                }
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CareBlue,
                                unfocusedBorderColor = CareBorder
                            )
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Jenis Kelamin",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                listOf("Laki-laki", "Perempuan").forEach { option ->
                                    val selected = jenisKelamin == option
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { jenisKelamin = option },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) CareBlueSoft else BackgroundLight,
                                        border = BorderStroke(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) CareBlue else CareBorder
                                        )
                                    ) {
                                        Text(
                                            text = option,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (selected) CareBlue else TextPrimary,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 12.dp)
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = alamat,
                            onValueChange = { alamat = it },
                            label = { Text("Alamat Lengkap") },
                            placeholder = { Text("Dusun / RT / RW / Desa", color = TextMuted) },
                            minLines = 2,
                            maxLines = 3,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CareBlue,
                                unfocusedBorderColor = CareBorder
                            )
                        )

                        val selectedAkun = uiState.keluargaAccounts.find { it.idAkun == selectedKeluargaId }
                        val keluargaLabel = selectedAkun?.let { "${it.namaLengkap} (@${it.username})" }
                            ?: "Belum ditautkan (opsional)"
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { showKeluargaDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            color = BackgroundLight,
                            border = BorderStroke(1.dp, CareBorder)
                        ) {
                            androidx.compose.foundation.layout.Box(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.FamilyRestroom,
                                            contentDescription = null,
                                            tint = CareBlue
                                        )
                                        Column {
                                            Text(
                                                text = "Akun Keluarga Pemantau",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = TextSecondary
                                            )
                                            Text(
                                                text = keluargaLabel,
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = FontWeight.Medium,
                                                color = TextPrimary
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.ArrowDropDown,
                                        contentDescription = "Pilih akun keluarga",
                                        tint = CareBlue
                                    )
                                }
                            }
                        }
                    }
                }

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
                            text = "Parameter Kesehatan Vital (Opsional)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Boleh dikosongkan jika peserta belum diperiksa.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        val sisVal = tensiSistolik.toIntOrNull()
                        val sisError = tensiSistolik.isNotEmpty() && (sisVal == null || sisVal !in 40..200)
                        val diaVal = tensiDiastolik.toIntOrNull()
                        val diaError = tensiDiastolik.isNotEmpty() && (diaVal == null || diaVal !in 20..200)
                        val gulaVal = gulaDarah.toIntOrNull()
                        val gulaError = gulaDarah.isNotEmpty() && (gulaVal == null || gulaVal !in 20..200)

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = tensiSistolik,
                                onValueChange = { input ->
                                    val digits = input.filter(Char::isDigit)
                                    if (digits.length <= 3) tensiSistolik = digits
                                },
                                label = { Text("Sistolik (mmHg)") },
                                placeholder = { Text("120") },
                                isError = sisError,
                                supportingText = {
                                    Text(if (sisError) "Rentang 40–200 mmHg" else "Maks. 200 mmHg")
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CareBlue,
                                    unfocusedBorderColor = CareBorder
                                )
                            )
                            OutlinedTextField(
                                value = tensiDiastolik,
                                onValueChange = { input ->
                                    val digits = input.filter(Char::isDigit)
                                    if (digits.length <= 3) tensiDiastolik = digits
                                },
                                label = { Text("Diastolik (mmHg)") },
                                placeholder = { Text("80") },
                                isError = diaError,
                                supportingText = {
                                    Text(if (diaError) "Rentang 20–200 mmHg" else "Maks. 200 mmHg")
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CareBlue,
                                    unfocusedBorderColor = CareBorder
                                )
                            )
                        }

                        OutlinedTextField(
                            value = gulaDarah,
                            onValueChange = { input ->
                                val digits = input.filter(Char::isDigit)
                                if (digits.length <= 3) gulaDarah = digits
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
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CareBlue,
                                unfocusedBorderColor = CareBorder
                            )
                        )
                    }
                }
            }
        }
    }
