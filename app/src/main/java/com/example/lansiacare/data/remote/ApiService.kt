package com.example.lansiacare.data.remote

import com.example.lansiacare.data.model.Akun
import com.example.lansiacare.data.model.ApiResponse
import com.example.lansiacare.data.model.AuthResponse
import com.example.lansiacare.data.model.Jadwal
import com.example.lansiacare.data.model.JadwalRequest
import com.example.lansiacare.data.model.Lansia
import com.example.lansiacare.data.model.LansiaRequest
import com.example.lansiacare.data.model.LoginRequest
import com.example.lansiacare.data.model.PemeriksaanRequest
import com.example.lansiacare.data.model.RefreshRequest
import com.example.lansiacare.data.model.RefreshResponse
import com.example.lansiacare.data.model.RegisterRequest
import com.example.lansiacare.data.model.UpdateProfileRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // ===== Auth & Profile =====
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<Akun>>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("auth/refresh")
    suspend fun refreshToken(@Body request: RefreshRequest): Response<RefreshResponse>

    @GET("auth/profile")
    suspend fun getProfile(): Response<ApiResponse<Akun>>

    @PUT("auth/profile")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): Response<ApiResponse<Akun>>

    @GET("auth/keluarga")
    suspend fun getKeluargaAccounts(): Response<ApiResponse<List<Akun>>>

    // ===== Lansia & Pemeriksaan Vital =====
    @GET("lansia")
    suspend fun getAllLansia(@Query("search") search: String? = null): Response<ApiResponse<List<Lansia>>>

    @GET("lansia/{id}")
    suspend fun getLansiaById(@Path("id") id: Int): Response<ApiResponse<Lansia>>

    @POST("lansia")
    suspend fun createLansia(@Body request: LansiaRequest): Response<ApiResponse<Lansia>>

    @PUT("lansia/{id}")
    suspend fun updateLansia(
        @Path("id") id: Int,
        @Body request: LansiaRequest
    ): Response<ApiResponse<Lansia>>

    @PUT("lansia/{id}/pemeriksaan")
    suspend fun updatePemeriksaanVital(
        @Path("id") id: Int,
        @Body request: PemeriksaanRequest
    ): Response<ApiResponse<Lansia>>

    @DELETE("lansia/{id}")
    suspend fun deleteLansia(@Path("id") id: Int): Response<ApiResponse<Lansia>>

    // ===== Jadwal Posyandu =====
    @GET("jadwal")
    suspend fun getAllJadwal(@Query("search") search: String? = null): Response<ApiResponse<List<Jadwal>>>

    @GET("jadwal/{id}")
    suspend fun getJadwalById(@Path("id") id: Int): Response<ApiResponse<Jadwal>>

    @POST("jadwal")
    suspend fun createJadwal(@Body request: JadwalRequest): Response<ApiResponse<Jadwal>>

    @PUT("jadwal/{id}")
    suspend fun updateJadwal(
        @Path("id") id: Int,
        @Body request: JadwalRequest
    ): Response<ApiResponse<Jadwal>>

    @DELETE("jadwal/{id}")
    suspend fun deleteJadwal(@Path("id") id: Int): Response<ApiResponse<Jadwal>>
}
