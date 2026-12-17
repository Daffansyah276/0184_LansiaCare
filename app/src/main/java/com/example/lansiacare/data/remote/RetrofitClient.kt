package com.example.lansiacare.data.remote

import android.content.Context
import com.example.lansiacare.data.local.TokenManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // 10.0.2.2 maps to host machine localhost:3000 on Android Emulator.
    // For a physical device on the same Wi-Fi, replace with your PC's local IPv4 address.
    const val BASE_URL = "http://10.0.2.2:3000/api/"

    @Volatile
    private var apiService: ApiService? = null

    @Volatile
    private var tokenManagerInstance: TokenManager? = null

    fun getTokenManager(context: Context): TokenManager {
        return tokenManagerInstance ?: synchronized(this) {
            tokenManagerInstance ?: TokenManager(context.applicationContext).also {
                tokenManagerInstance = it
            }
        }
    }

    fun getApiService(context: Context): ApiService {
        return apiService ?: synchronized(this) {
            apiService ?: createApiService(getTokenManager(context)).also {
                apiService = it
            }
        }
    }

