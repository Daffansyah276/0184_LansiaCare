package com.example.lansiacare.ui.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Main : Screen("main")

    data object LansiaDetail : Screen("lansia_detail/{id}") {
        fun createRoute(id: Int) = "lansia_detail/$id"
    }

    data object LansiaForm : Screen("lansia_form?id={id}") {
        fun createRoute(id: Int? = null): String =
            if (id != null) "lansia_form?id=$id" else "lansia_form"
    }

    data object JadwalForm : Screen("jadwal_form?id={id}") {
        fun createRoute(id: Int? = null): String =
            if (id != null) "jadwal_form?id=$id" else "jadwal_form"
    }
}
