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
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.lansiacare.data.model.Jadwal
import com.example.lansiacare.ui.components.ConfirmDeleteDialog
import com.example.lansiacare.ui.components.EmptyStateView
import com.example.lansiacare.ui.components.ErrorBanner
import com.example.lansiacare.ui.components.JadwalCard
import com.example.lansiacare.ui.components.LansiaSearchBar
import com.example.lansiacare.ui.components.LoadingStateView
import com.example.lansiacare.ui.theme.BackgroundLight
import com.example.lansiacare.ui.theme.CareBlue
import com.example.lansiacare.ui.theme.TextPrimary
import com.example.lansiacare.ui.theme.TextSecondary
import com.example.lansiacare.ui.viewmodel.JadwalUiState

@Composable
fun JadwalScreen(
    uiState: JadwalUiState,
    isPetugas: Boolean,
    onSearchChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onAddClick: () -> Unit,
    onEditClick: (Jadwal) -> Unit,
    onDeleteConfirm: (Int) -> Unit
) {
    var jadwalToDelete by remember { mutableStateOf<Jadwal?>(null) }

    if (jadwalToDelete != null) {
        ConfirmDeleteDialog(
            title = "Hapus Jadwal Posyandu?",
            message = "Agenda \"${jadwalToDelete?.namaKegiatan}\" akan dihapus permanen dari daftar jadwal.",
            isLoading = uiState.isSubmitting,
            onConfirm = {
                val target = jadwalToDelete
                jadwalToDelete = null
                if (target != null) {
                    onDeleteConfirm(target.idJadwal)
                }
            },
            onDismiss = { jadwalToDelete = null }
        )
    }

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
                        text = "Jadwal Posyandu",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = if (isPetugas) "Kelola agenda kegiatan Posyandu" else "Informasi agenda Posyandu terkini",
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
                placeholder = "Cari kegiatan, tanggal, atau lokasi..."
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (!uiState.errorMessage.isNullOrBlank()) {
                ErrorBanner(
                    message = uiState.errorMessage,
                    onRetry = onRefresh
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            when {
                uiState.isLoading && uiState.jadwalList.isEmpty() -> {
                    LoadingStateView("Memuat jadwal kegiatan Posyandu...")
                }
                uiState.jadwalList.isEmpty() -> {
                    EmptyStateView(
                        title = "Belum ada jadwal kegiatan",
                        subtitle = if (uiState.searchQuery.isNotBlank()) {
                            "Tidak ada jadwal yang cocok dengan \"${uiState.searchQuery}\"."
                        } else if (isPetugas) {
                            "Tekan tombol + di kanan bawah untuk membuat jadwal kegiatan Posyandu."
                        } else {
                            "Belum ada jadwal kegiatan Posyandu yang dipublikasikan."
                        },
                        icon = Icons.Rounded.EventBusy
                    )
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(top = 4.dp, bottom = 92.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.jadwalList, key = { it.idJadwal }) { jadwal ->
                            JadwalCard(
                                jadwal = jadwal,
                                isPetugas = isPetugas,
                                onEdit = { onEditClick(jadwal) },
                                onDelete = { jadwalToDelete = jadwal }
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
                Icon(Icons.Rounded.Add, contentDescription = "Tambah Jadwal")
            }
        }
    }
}
