package com.example.lansiacare.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Elderly
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.lansiacare.ui.components.EmptyStateView
import com.example.lansiacare.ui.components.ErrorBanner
import com.example.lansiacare.ui.components.LansiaCard
import com.example.lansiacare.ui.components.LansiaSearchBar
import com.example.lansiacare.ui.components.LoadingStateView
import com.example.lansiacare.ui.theme.BackgroundLight
import com.example.lansiacare.ui.theme.CareBlue
import com.example.lansiacare.ui.theme.CareBlueSoft
import com.example.lansiacare.ui.theme.TextPrimary
import com.example.lansiacare.ui.theme.TextSecondary
import com.example.lansiacare.ui.viewmodel.LansiaFilter
import com.example.lansiacare.ui.viewmodel.LansiaUiState

@Composable
fun LansiaListScreen(
    uiState: LansiaUiState,
    isPetugas: Boolean,
    onSearchChange: (String) -> Unit,
    onFilterChange: (LansiaFilter) -> Unit,
    onRefresh: () -> Unit,
    onLansiaClick: (Int) -> Unit,
    onAddClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Data Peserta Lansia",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = if (isPetugas) "Kelola biodata & hasil pemeriksaan" else "Riwayat & hasil pemeriksaan keluarga Anda",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }

                IconButton(onClick = onRefresh) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Muat ulang",
                        tint = CareBlue
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LansiaSearchBar(
                query = uiState.searchQuery,
                onQueryChange = onSearchChange,
                placeholder = "Cari nama lengkap atau NIK..."
            )

            if (isPetugas) {
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = uiState.activeFilter == LansiaFilter.SEMUA,
                        onClick = { onFilterChange(LansiaFilter.SEMUA) },
                        label = { Text("Semua") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CareBlueSoft,
                            selectedLabelColor = CareBlue
                        )
                    )
                    FilterChip(
                        selected = uiState.activeFilter == LansiaFilter.SUDAH_DIPERIKSA,
                        onClick = { onFilterChange(LansiaFilter.SUDAH_DIPERIKSA) },
                        label = { Text("Sudah Diperiksa") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CareBlueSoft,
                            selectedLabelColor = CareBlue
                        )
                    )
                    FilterChip(
                        selected = uiState.activeFilter == LansiaFilter.BELUM_DIPERIKSA,
                        onClick = { onFilterChange(LansiaFilter.BELUM_DIPERIKSA) },
                        label = { Text("Belum Diperiksa") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CareBlueSoft,
                            selectedLabelColor = CareBlue
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (!uiState.errorMessage.isNullOrBlank()) {
                ErrorBanner(
                    message = uiState.errorMessage,
                    onRetry = onRefresh
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            val items = if (isPetugas) uiState.filteredList else uiState.lansiaList
            when {
                uiState.isLoading && items.isEmpty() -> {
                    LoadingStateView("Memuat daftar peserta lansia...")
                }
                items.isEmpty() -> {
                    EmptyStateView(
                        title = "Belum ada data peserta lansia",
                        subtitle = if (uiState.searchQuery.isNotBlank()) {
                            "Tidak ada peserta yang cocok dengan kata kunci \"${uiState.searchQuery}\"."
                        } else if (isPetugas) {
                            "Tekan tombol + di kanan bawah untuk mendaftarkan peserta lansia baru."
                        } else {
                            "Belum ada data peserta lansia yang ditautkan ke akun keluarga Anda."
                        },
                        icon = Icons.Rounded.Elderly
                    )
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(top = 4.dp, bottom = 92.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(items, key = { it.idLansia }) { lansia ->
                            LansiaCard(
                                lansia = lansia,
                                onClick = { onLansiaClick(lansia.idLansia) }
                            )
                        }
                    }
                }
            }
        }

        if (isPetugas) {
            FloatingActionButton(
                onClick = onAddClick,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 20.dp),
                shape = RoundedCornerShape(16.dp),
                containerColor = CareBlue,
                contentColor = Color.White
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Tambah Peserta Lansia")
            }
        }
    }
}
