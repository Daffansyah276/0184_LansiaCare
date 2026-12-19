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

    suspend fun getJadwalById(id: Int): Resource<Jadwal> {
        return try {
            val response = apiService.getJadwalById(id)
            if (response.isSuccessful) {
                val item = response.body()?.data
                if (item != null) {
                    Resource.Success(item)
                } else {
                    Resource.Error("Data jadwal kegiatan tidak ditemukan.")
                }
            } else {
                NetworkUtils.parseError(response)
            }
        } catch (e: Exception) {
            NetworkUtils.handleException(e)
        }
    }

    suspend fun createJadwal(request: JadwalRequest): Resource<Jadwal> {
        return try {
            val response = apiService.createJadwal(request)
            if (response.isSuccessful) {
                val body = response.body()
                val item = body?.data
                if (item != null) {
                    Resource.Success(item, body.message ?: "Jadwal kegiatan Posyandu berhasil ditambahkan.")
                } else {
                    Resource.Error("Gagal menyimpan jadwal kegiatan.")
                }
            } else {
                NetworkUtils.parseError(response)
            }
        } catch (e: Exception) {
            NetworkUtils.handleException(e)
        }
    }

    suspend fun updateJadwal(id: Int, request: JadwalRequest): Resource<Jadwal> {
        return try {
            val response = apiService.updateJadwal(id, request)
            if (response.isSuccessful) {
                val body = response.body()
                val item = body?.data
                if (item != null) {
                    Resource.Success(item, body.message ?: "Jadwal kegiatan Posyandu berhasil diperbarui.")
                } else {
                    Resource.Error("Gagal memperbarui jadwal kegiatan.")
                }
            } else {
                NetworkUtils.parseError(response)
            }
        } catch (e: Exception) {
            NetworkUtils.handleException(e)
        }
    }

    suspend fun deleteJadwal(id: Int): Resource<Unit> {
        return try {
            val response = apiService.deleteJadwal(id)
            if (response.isSuccessful) {
                Resource.Success(Unit, response.body()?.message ?: "Jadwal kegiatan Posyandu berhasil dihapus.")
            } else {
                NetworkUtils.parseError(response)
            }
        } catch (e: Exception) {
            NetworkUtils.handleException(e)
        }
    }
}
