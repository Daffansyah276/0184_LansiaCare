package com.example.lansiacare.data.repository

import com.example.lansiacare.data.model.ErrorResponse
import com.google.gson.Gson
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

object NetworkUtils {
    private val gson = Gson()

    fun <T> parseError(response: Response<T>): Resource.Error {
        val code = response.code()
        val rawBody = try {
            response.errorBody()?.string()
        } catch (_: Exception) {
            null
        }
        val parsedMessage = if (!rawBody.isNullOrBlank()) {
            try {
                gson.fromJson(rawBody, ErrorResponse::class.java)?.message
            } catch (_: Exception) {
                null
            }
        } else {
            null
        }

        val fallback = when (code) {
            400 -> "Permintaan tidak valid. Periksa kembali data yang diisi."
            401 -> "Sesi berakhir atau kredensial tidak sesuai. Silakan masuk kembali."
            403 -> "Akses ditolak. Fitur ini hanya tersedia untuk Petugas."
            404 -> "Data tidak ditemukan."
            500 -> "Terjadi gangguan pada server. Coba lagi nanti."
            else -> "Terjadi kesalahan ($code)."
        }

        return Resource.Error(
            message = parsedMessage?.takeIf { it.isNotBlank() } ?: fallback,
            code = code
        )
    }

    fun handleException(e: Exception): Resource.Error {
        return when (e) {
            is SocketTimeoutException -> Resource.Error("Koneksi ke server habis waktu. Pastikan server API aktif dan izin akses jaringan lokal (Perangkat di sekitar) sudah diberikan.")
            is IOException -> Resource.Error("Tidak dapat terhubung ke server. Pastikan server API aktif dan koneksi stabil.")
            else -> Resource.Error(e.localizedMessage ?: "Terjadi kesalahan yang tidak diketahui.")
        }
    }
}
