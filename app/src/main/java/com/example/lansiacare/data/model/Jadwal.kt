package com.example.lansiacare.data.model

import com.google.gson.annotations.SerializedName

data class Jadwal(
    @SerializedName("id_jadwal")
    val idJadwal: Int,
    @SerializedName("nama_kegiatan")
    val namaKegiatan: String,
    val tanggal: String,
    val waktu: String,
    val lokasi: String,
    val keterangan: String? = null,
    @SerializedName("id_akun")
    val idAkun: Int? = null
)

data class JadwalRequest(
    @SerializedName("nama_kegiatan")
    val namaKegiatan: String,
    val tanggal: String,
    val waktu: String,
    val lokasi: String,
    val keterangan: String? = null
)
