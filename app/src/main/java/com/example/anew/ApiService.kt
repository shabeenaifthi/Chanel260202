package com.example.anew

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Url

interface ApiService {
    // For GitHub fallback or dynamic links
    @GET
    suspend fun getExternalProducts(@Url url: String): ProductResponse

    // Products works with relative path
    @GET("api/products")
    suspend fun getProducts(): ProductResponse

    // FORCE Login/Register to hit the exact absolute URL
    @POST("https://web-production-9358e.up.railway.app/api/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("https://web-production-9358e.up.railway.app/api/register")
    suspend fun register(@Body request: LoginRequest): LoginResponse

    // Fixed: Must point to api/user to match Laravel routes/api.php
    @GET("api/user")
    suspend fun getUser(): LaravelUser
}

data class LaravelUser(
    val id: Int,
    val name: String,
    val email: String
)
