package com.example.anew

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {

    // Final Corrected Base URL ending with /api/
    private const val BASE_URL = "https://web-production-9358e.up.railway.app/api/"

    // This interceptor will automatically add the Authorization header to requests.
    private val authInterceptor = okhttp3.Interceptor { chain ->
        val token = TokenManager.getToken()
        val requestBuilder = chain.request().newBuilder()
            .addHeader("Accept", "application/json")
            .addHeader("X-Requested-With", "XMLHttpRequest")
        
        if (token != null) {
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }
        chain.proceed(requestBuilder.build())
    }

    // This interceptor logs network requests and responses to Logcat.
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // The OkHttpClient includes our interceptors.
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .build()

    // The Retrofit instance that uses our custom client.
    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    /**
     * Provides a singleton instance of the ApiService.
     */
    val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }
}
