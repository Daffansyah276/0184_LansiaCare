package com.example.lansiacare.data.repository

import com.example.lansiacare.data.model.Jadwal
import com.example.lansiacare.data.model.JadwalRequest
import com.example.lansiacare.data.remote.ApiService

class JadwalRepository(private val apiService: ApiService) {

    suspend fun getAllJadwal(search: String? = null): Resource<List<Jadwal>> {
        return try {
            val query = search?.trim()?.takeIf { it.isNotEmpty() }
            val response = apiService.getAllJadwal(query)
            if (response.isSuccessful) {
                val list = response.body()?.data ?: emptyList()
                Resource.Success(list)
            } else {
                NetworkUtils.parseError(response)
            }
        } catch (e: Exception) {
            NetworkUtils.handleException(e)
        }
    }

}
