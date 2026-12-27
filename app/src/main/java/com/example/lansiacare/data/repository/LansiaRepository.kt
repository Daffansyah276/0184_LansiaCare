package com.example.lansiacare.data.repository

import com.example.lansiacare.data.model.Akun
import com.example.lansiacare.data.model.Lansia
import com.example.lansiacare.data.model.LansiaRequest
import com.example.lansiacare.data.model.PemeriksaanRequest
import com.example.lansiacare.data.remote.ApiService

class LansiaRepository(private val apiService: ApiService) {

    suspend fun getKeluargaAccounts(): Resource<List<Akun>> {
        return try {
            val response = apiService.getKeluargaAccounts()
            if (response.isSuccessful) {
                Resource.Success(response.body()?.data ?: emptyList())
            } else {
                NetworkUtils.parseError(response)
            }
        } catch (e: Exception) {
            NetworkUtils.handleException(e)
        }
    }

    suspend fun getAllLansia(search: String? = null): Resource<List<Lansia>> {
        return try {
            val query = search?.trim()?.takeIf { it.isNotEmpty() }
            val response = apiService.getAllLansia(query)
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

    suspend fun getLansiaById(id: Int): Resource<Lansia> {
        return try {
            val response = apiService.getLansiaById(id)
            if (response.isSuccessful) {
                val item = response.body()?.data
                if (item != null) {
                    Resource.Success(item)
                } else {
                    Resource.Error("Data peserta lansia tidak ditemukan.")
                }
            } else {
                NetworkUtils.parseError(response)
            }
        } catch (e: Exception) {
            NetworkUtils.handleException(e)
        }
    }

    suspend fun createLansia(request: LansiaRequest): Resource<Lansia> {
        return try {
            val response = apiService.createLansia(request)
            if (response.isSuccessful) {
                val body = response.body()
                val item = body?.data
                if (item != null) {
                    Resource.Success(item, body.message ?: "Data peserta lansia berhasil ditambahkan.")
                } else {
                    Resource.Error("Gagal menyimpan data peserta.")
                }
            } else {
                NetworkUtils.parseError(response)
            }
        } catch (e: Exception) {
            NetworkUtils.handleException(e)
        }
    }

    suspend fun updateLansia(id: Int, request: LansiaRequest): Resource<Lansia> {
        return try {
            val response = apiService.updateLansia(id, request)
            if (response.isSuccessful) {
                val body = response.body()
                val item = body?.data
                if (item != null) {
                    Resource.Success(item, body.message ?: "Data peserta lansia berhasil diperbarui.")
                } else {
                    Resource.Error("Gagal memperbarui data peserta.")
                }
            } else {
                NetworkUtils.parseError(response)
            }
        } catch (e: Exception) {
            NetworkUtils.handleException(e)
        }
    }

    suspend fun updatePemeriksaanVital(id: Int, request: PemeriksaanRequest): Resource<Lansia> {
        return try {
            val response = apiService.updatePemeriksaanVital(id, request)
            if (response.isSuccessful) {
                val body = response.body()
                val item = body?.data
                if (item != null) {
                    Resource.Success(item, body.message ?: "Parameter kesehatan vital berhasil diperbarui.")
                } else {
                    Resource.Error("Gagal memperbarui pemeriksaan.")
                }
            } else {
                NetworkUtils.parseError(response)
            }
        } catch (e: Exception) {
            NetworkUtils.handleException(e)
        }
    }

    suspend fun deleteLansia(id: Int): Resource<Unit> {
        return try {
            val response = apiService.deleteLansia(id)
            if (response.isSuccessful) {
                Resource.Success(Unit, response.body()?.message ?: "Data peserta lansia berhasil dihapus.")
            } else {
                NetworkUtils.parseError(response)
            }
        } catch (e: Exception) {
            NetworkUtils.handleException(e)
        }
    }
}
