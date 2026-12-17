package com.example.lansiacare.data.model

import com.google.gson.annotations.SerializedName

data class Akun(
    @SerializedName("id_akun")
    val idAkun: Int,
    @SerializedName("nama_lengkap")
    val namaLengkap: String,
    val username: String,
    val role: String,
    @SerializedName("created_at")
    val createdAt: String? = null
)

data class RegisterRequest(
    @SerializedName("nama_lengkap")
    val namaLengkap: String,
    val username: String,
    val password: String,
    val role: String
)

data class LoginRequest(
    val username: String,
    val password: String
)

data class RefreshRequest(
    @SerializedName("refresh_token")
    val refreshToken: String
)

data class UpdateProfileRequest(
    @SerializedName("nama_lengkap")
    val namaLengkap: String,
    val username: String,
    val password: String? = null
)
