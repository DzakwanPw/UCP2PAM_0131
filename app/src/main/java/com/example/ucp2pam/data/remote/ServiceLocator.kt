package com.example.ucp2pam.data.remote

import android.content.Context
import com.example.ucp2pam.data.local.TokenManager
import com.example.ucp2pam.data.repository.Repository
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Penyedia dependency sederhana (tanpa Hilt).
 * Dipanggil sekali dari MainActivity: ServiceLocator.init(applicationContext)
 */
object ServiceLocator {

    // Emulator Android -> localhost PC = 10.0.2.2
    // HP fisik: ganti dengan IP PC, mis. "http://192.168.1.10:3000/api/v1/"
    const val BASE_URL = "http://192.168.1.6:3000/api/v1/"

    private lateinit var appContext: Context

    fun init(context: Context) {
        if (!::appContext.isInitialized) {
            appContext = context.applicationContext
        }
    }

    val tokenManager: TokenManager by lazy { TokenManager(appContext) }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenManager))
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    val repository: Repository by lazy { Repository(api, tokenManager) }
}