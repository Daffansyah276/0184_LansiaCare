package com.example.lansiacare.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.lansiacare.data.remote.RetrofitClient
import com.example.lansiacare.data.repository.AuthRepository
import com.example.lansiacare.data.repository.JadwalRepository
import com.example.lansiacare.data.repository.LansiaRepository

class AppViewModelFactory(context: Context) : ViewModelProvider.Factory {

    private val appContext = context.applicationContext
    private val tokenManager by lazy { RetrofitClient.getTokenManager(appContext) }
    private val apiService by lazy { RetrofitClient.getApiService(appContext) }

    private val authRepository by lazy { AuthRepository(apiService, tokenManager) }
    private val lansiaRepository by lazy { LansiaRepository(apiService) }
    private val jadwalRepository by lazy { JadwalRepository(apiService) }

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> AuthViewModel(authRepository) as T
            modelClass.isAssignableFrom(LansiaViewModel::class.java) -> LansiaViewModel(lansiaRepository) as T
            modelClass.isAssignableFrom(JadwalViewModel::class.java) -> JadwalViewModel(jadwalRepository) as T
            modelClass.isAssignableFrom(ProfileViewModel::class.java) -> ProfileViewModel(authRepository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
