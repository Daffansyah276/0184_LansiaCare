package com.example.lansiacare.data.repository

import com.example.lansiacare.data.local.TokenManager
import com.example.lansiacare.data.local.UserSession
import com.example.lansiacare.data.model.Akun
import com.example.lansiacare.data.model.LoginRequest
import com.example.lansiacare.data.model.RegisterRequest
import com.example.lansiacare.data.model.UpdateProfileRequest
import com.example.lansiacare.data.remote.ApiService
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    val sessionFlow: Flow<UserSession> = tokenManager.sessionFlow

    suspend fun register(
        namaLengkap: String,
        username: String,
        password: String,
        role: String
    ): Resource<Akun> {
        return try {
            val response = apiService.register(
                RegisterRequest(
                    namaLengkap = namaLengkap.trim(),
                    username = username.trim(),
                    password = password,
                    role = role
                )
            )
            if (response.isSuccessful) {
                val body = response.body()
                val akun = body?.data
                if (akun != null) {
                    Resource.Success(akun, body.message ?: "Registrasi akun berhasil.")
                } else {
                    Resource.Error("Respons server tidak valid.")
                }
            } else {
                NetworkUtils.parseError(response)
            }
        } catch (e: Exception) {
            NetworkUtils.handleException(e)
        }
    }

    suspend fun login(username: String, password: String): Resource<Akun> {
        return try {
            val response = apiService.login(
                LoginRequest(
                    username = username.trim(),
                    password = password
                )
            )
            if (response.isSuccessful) {
                val body = response.body()
                val token = body?.token
                val akun = body?.data
                if (!token.isNullOrBlank() && akun != null) {
                    tokenManager.saveSession(token, body.refreshToken, akun)
                    Resource.Success(akun, body.message ?: "Login berhasil.")
                } else {
                    Resource.Error("Token autentikasi tidak diterima dari server.")
                }
            } else {
                NetworkUtils.parseError(response)
            }
        } catch (e: Exception) {
            NetworkUtils.handleException(e)
        }
    }

    suspend fun getProfile(): Resource<Akun> {
        return try {
            val response = apiService.getProfile()
            if (response.isSuccessful) {
                val akun = response.body()?.data
                if (akun != null) {
                    tokenManager.updateProfileInfo(akun)
                    Resource.Success(akun)
                } else {
                    Resource.Error("Profil tidak ditemukan.")
                }
            } else {
                NetworkUtils.parseError(response)
            }
        } catch (e: Exception) {
            NetworkUtils.handleException(e)
        }
    }

    suspend fun updateProfile(
        namaLengkap: String,
        username: String,
        password: String?
    ): Resource<Akun> {
        return try {
            val cleanPassword = password?.takeIf { it.isNotBlank() }
            val response = apiService.updateProfile(
                UpdateProfileRequest(
                    namaLengkap = namaLengkap.trim(),
                    username = username.trim(),
                    password = cleanPassword
                )
            )
            if (response.isSuccessful) {
                val body = response.body()
                val akun = body?.data
                if (akun != null) {
                    tokenManager.updateProfileInfo(akun)
                    Resource.Success(akun, body.message ?: "Profil akun berhasil diperbarui.")
                } else {
                    Resource.Error("Gagal memperbarui profil.")
                }
            } else {
                NetworkUtils.parseError(response)
            }
        } catch (e: Exception) {
            NetworkUtils.handleException(e)
        }
    }

    suspend fun logout() {
        tokenManager.clearSession()
    }
}
