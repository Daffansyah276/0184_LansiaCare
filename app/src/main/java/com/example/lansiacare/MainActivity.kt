package com.example.lansiacare

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import com.example.lansiacare.ui.navigation.LansiaCareNavGraph
import com.example.lansiacare.ui.theme.LansiaCareTheme

class MainActivity : ComponentActivity() {

    private val localNetworkPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Jika ditolak, error koneksi ditangani oleh layer repository */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestLocalNetworkPermissionIfNeeded()
        enableEdgeToEdge()
        setContent {
            LansiaCareTheme {
                LansiaCareNavGraph()
            }
        }
    }

    private fun requestLocalNetworkPermissionIfNeeded() {
        // Mulai Android 17 (API 37), akses ke alamat jaringan lokal (mis. 10.0.2.2 dari emulator)
        // diblokir kecuali aplikasi memegang izin runtime ACCESS_LOCAL_NETWORK.
        if (Build.VERSION.SDK_INT >= 37 &&
            checkSelfPermission(Manifest.permission.ACCESS_LOCAL_NETWORK) != PackageManager.PERMISSION_GRANTED
        ) {
            localNetworkPermissionLauncher.launch(Manifest.permission.ACCESS_LOCAL_NETWORK)
        }
    }
}
