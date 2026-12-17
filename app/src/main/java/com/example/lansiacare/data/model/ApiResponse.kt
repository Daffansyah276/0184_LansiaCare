package com.example.lansiacare.data.model

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    val status: String,
    val message: String? = null,
    val data: T? = null
)

data class AuthResponse(
    val status: String,
    val message: String? = null,
    val token: String? = null,
    @SerializedName("refresh_token")
    val refreshToken: String? = null,
    val data: Akun? = null
)

data class RefreshResponse(
    val status: String,
    val message: String? = null,
    val token: String? = null,
    @SerializedName("refresh_token")
    val refreshToken: String? = null
)

data class ErrorResponse(
    val status: String? = null,
    val message: String? = null
)
