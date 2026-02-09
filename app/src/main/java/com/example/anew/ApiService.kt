package com.example.anew

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Url

interface ApiService {
    // For GitHub fallback or dynamic links
    @GET
    suspend fun getExternalProducts(@Url url: String): ProductResponse

    // Explicitly using the 'api/' prefix to match Laravel routes exactly
    @GET("api/products")
    suspend fun getProducts(): ProductResponse

    @POST("api/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("api/register")
    suspend fun register(@Body request: LoginRequest): LoginResponse

    @POST("api/logout")
    suspend fun logout(): LogoutResponse

    @GET("api/user")
    suspend fun getUser(): LaravelUser
}

data class LaravelUser(
    val id: Int,
    val name: String,
    val email: String
)
