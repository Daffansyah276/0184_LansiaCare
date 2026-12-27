package com.example.lansiacare.data.model

import com.google.gson.annotations.SerializedName

data class Lansia(
    @SerializedName("id_lansia")
    val idLansia: Int,
    val nik: String,
    @SerializedName("nama_lengkap")
    val namaLengkap: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String,
    @SerializedName("jenis_kelamin")
    val jenisKelamin: String,
    val alamat: String,
    @SerializedName("tensi_sistolik")
    val tensiSistolik: Int? = null,
    @SerializedName("tensi_diastolik")
    val tensiDiastolik: Int? = null,
    @SerializedName("gula_darah")
    val gulaDarah: Int? = null,
    @SerializedName("tanggal_periksa")
    val tanggalPeriksa: String? = null,
    @SerializedName("id_akun")
    val idAkun: Int? = null
)

data class LansiaRequest(
    val nik: String,
    @SerializedName("nama_lengkap")
    val namaLengkap: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String,
    @SerializedName("jenis_kelamin")
    val jenisKelamin: String,
    val alamat: String,
    @SerializedName("tensi_sistolik")
    val tensiSistolik: Int? = null,
    @SerializedName("tensi_diastolik")
    val tensiDiastolik: Int? = null,
    @SerializedName("gula_darah")
    val gulaDarah: Int? = null,
    @SerializedName("tanggal_periksa")
    val tanggalPeriksa: String? = null,
    @SerializedName("id_akun")
    val idAkun: Int? = null
)

data class PemeriksaanRequest(
    @SerializedName("tensi_sistolik")
    val tensiSistolik: Int,
    @SerializedName("tensi_diastolik")
    val tensiDiastolik: Int,
    @SerializedName("gula_darah")
    val gulaDarah: Int,
    @SerializedName("tanggal_periksa")
    val tanggalPeriksa: String? = null
)
