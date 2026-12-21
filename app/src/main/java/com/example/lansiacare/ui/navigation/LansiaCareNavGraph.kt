package com.example.lansiacare.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.lansiacare.data.local.UserSession
import com.example.lansiacare.ui.screens.JadwalFormScreen
import com.example.lansiacare.ui.screens.LansiaDetailScreen
import com.example.lansiacare.ui.screens.LansiaFormScreen
import com.example.lansiacare.ui.screens.LoginScreen
import com.example.lansiacare.ui.screens.MainScreen
import com.example.lansiacare.ui.screens.RegisterScreen
import com.example.lansiacare.ui.screens.SplashScreen
import com.example.lansiacare.ui.viewmodel.AppViewModelFactory
import com.example.lansiacare.ui.viewmodel.AuthViewModel
import com.example.lansiacare.ui.viewmodel.JadwalViewModel
import com.example.lansiacare.ui.viewmodel.LansiaViewModel
import com.example.lansiacare.ui.viewmodel.ProfileViewModel

@Composable
fun LansiaCareNavGraph() {
    val context = LocalContext.current
    val factory = AppViewModelFactory(context)

    val authViewModel: AuthViewModel = viewModel(factory = factory)
    val lansiaViewModel: LansiaViewModel = viewModel(factory = factory)
    val jadwalViewModel: JadwalViewModel = viewModel(factory = factory)
    val profileViewModel: ProfileViewModel = viewModel(factory = factory)

    val session by authViewModel.sessionState.collectAsStateWithLifecycle()
    val navController = rememberNavController()

    LaunchedEffect(session) {
        val currentRoute = navController.currentBackStackEntry?.destination?.route
        if (session != null &&
            !session!!.isLoggedIn &&
            currentRoute != null &&
            currentRoute != Screen.Splash.route &&
            currentRoute != Screen.Login.route &&
            currentRoute != Screen.Register.route
        ) {
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                session = session,
                onNavigateToHome = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                authViewModel = authViewModel,
                onRegisterSuccess = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Main.route) {
            val activeSession = session ?: UserSession()
            MainScreen(
                session = activeSession,
                lansiaViewModel = lansiaViewModel,
                jadwalViewModel = jadwalViewModel,
                profileViewModel = profileViewModel,
                onNavigateToLansiaDetail = { id ->
                    navController.navigate(Screen.LansiaDetail.createRoute(id))
                },
                onNavigateToAddLansia = {
                    lansiaViewModel.clearSelectedLansia()
                    navController.navigate(Screen.LansiaForm.createRoute())
                },
                onNavigateToAddJadwal = {
                    navController.navigate(Screen.JadwalForm.createRoute())
                },
                onNavigateToEditJadwal = { id ->
                    navController.navigate(Screen.JadwalForm.createRoute(id))
                },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.LansiaDetail.route,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: return@composable
            val isPetugas = session?.isPetugas == true
            LansiaDetailScreen(
                lansiaId = id,
                isPetugas = isPetugas,
                viewModel = lansiaViewModel,
                onBack = { navController.popBackStack() },
                onEditBiodata = { editId ->
                    navController.navigate(Screen.LansiaForm.createRoute(editId))
                }
            )
        }

        composable(
            route = Screen.LansiaForm.route,
            arguments = listOf(
                navArgument("id") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val rawId = backStackEntry.arguments?.getInt("id") ?: -1
            val editingId = if (rawId > 0) rawId else null
            LansiaFormScreen(
                editingId = editingId,
                viewModel = lansiaViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.JadwalForm.route,
            arguments = listOf(
                navArgument("id") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val rawId = backStackEntry.arguments?.getInt("id") ?: -1
            val editingId = if (rawId > 0) rawId else null
            JadwalFormScreen(
                editingId = editingId,
                viewModel = jadwalViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
