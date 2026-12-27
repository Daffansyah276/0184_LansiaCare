package com.example.lansiacare.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Elderly
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lansiacare.data.local.UserSession
import com.example.lansiacare.ui.theme.BackgroundLight
import com.example.lansiacare.ui.theme.CareBlue
import com.example.lansiacare.ui.viewmodel.JadwalViewModel
import com.example.lansiacare.ui.viewmodel.LansiaViewModel
import com.example.lansiacare.ui.viewmodel.ProfileViewModel
import kotlinx.coroutines.launch

private data class BottomNavTab(
    val label: String,
    val icon: ImageVector
)

@Composable
fun MainScreen(
    session: UserSession,
    lansiaViewModel: LansiaViewModel,
    jadwalViewModel: JadwalViewModel,
    profileViewModel: ProfileViewModel,
    onNavigateToLansiaDetail: (Int) -> Unit,
    onNavigateToAddLansia: () -> Unit,
    onNavigateToAddJadwal: () -> Unit,
    onNavigateToEditJadwal: (Int) -> Unit,
    onLogout: () -> Unit
) {
    val lansiaState by lansiaViewModel.uiState.collectAsStateWithLifecycle()
    val jadwalState by jadwalViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    val tabs = remember {
        listOf(
            BottomNavTab("Beranda", Icons.Rounded.Home),
            BottomNavTab("Lansia", Icons.Rounded.Elderly),
            BottomNavTab("Jadwal", Icons.Rounded.CalendarMonth),
            BottomNavTab("Profil", Icons.Rounded.Person)
        )
    }

    LaunchedEffect(Unit) {
        lansiaViewModel.loadLansia()
        jadwalViewModel.loadJadwal()
    }

    LaunchedEffect(lansiaState.actionMessage) {
        if (!lansiaState.actionMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(lansiaState.actionMessage!!)
            lansiaViewModel.consumeMessages()
        }
    }

    LaunchedEffect(jadwalState.actionMessage) {
        if (!jadwalState.actionMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(jadwalState.actionMessage!!)
            jadwalViewModel.consumeMessages()
        }
    }

    Scaffold(
        containerColor = BackgroundLight,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            // CareSync-inspired rounded blue bottom navigation bar
            Surface(
                modifier = Modifier.clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                color = CareBlue,
                shadowElevation = 8.dp
            ) {
                NavigationBar(
                    containerColor = Color.Transparent,
                    tonalElevation = 0.dp
                ) {
                    tabs.forEachIndexed { index, tab ->
                        val selected = selectedTab == index
                        NavigationBarItem(
                            selected = selected,
                            onClick = { selectedTab = index },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CareBlue,
                                selectedTextColor = Color.White,
                                indicatorColor = Color.White,
                                unselectedIconColor = Color.White.copy(alpha = 0.78f),
                                unselectedTextColor = Color.White.copy(alpha = 0.78f)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> HomeTabScreen(
                    session = session,
                    lansiaList = lansiaState.lansiaList,
                    jadwalList = jadwalState.jadwalList,
                    onGoToLansiaTab = { selectedTab = 1 },
                    onGoToJadwalTab = { selectedTab = 2 },
                    onGoToProfileTab = { selectedTab = 3 },
                    onAddLansia = onNavigateToAddLansia,
                    onAddJadwal = onNavigateToAddJadwal
                )
                1 -> LansiaListScreen(
                    uiState = lansiaState,
                    isPetugas = session.isPetugas,
                    onSearchChange = lansiaViewModel::onSearchQueryChange,
                    onFilterChange = lansiaViewModel::setFilter,
                    onRefresh = { lansiaViewModel.loadLansia() },
                    onLansiaClick = onNavigateToLansiaDetail,
                    onAddClick = onNavigateToAddLansia
                )
                2 -> JadwalScreen(
                    uiState = jadwalState,
                    isPetugas = session.isPetugas,
                    onSearchChange = jadwalViewModel::onSearchQueryChange,
                    onRefresh = { jadwalViewModel.loadJadwal() },
                    onAddClick = onNavigateToAddJadwal,
                    onEditClick = { jadwal -> onNavigateToEditJadwal(jadwal.idJadwal) },
                    onDeleteConfirm = { id -> jadwalViewModel.deleteJadwal(id) }
                )
                3 -> ProfileScreen(
                    session = session,
                    totalLansia = lansiaState.lansiaList.size,
                    totalJadwal = jadwalState.jadwalList.size,
                    profileViewModel = profileViewModel,
                    onShowMessage = { msg ->
                        scope.launch { snackbarHostState.showSnackbar(msg) }
                    },
                    onLogout = onLogout
                )
            }
        }
    }
}
