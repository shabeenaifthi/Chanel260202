package com.example.anew

import com.google.gson.annotations.SerializedName

data class User(
    val uid: String,
    val email: String,
    val displayName: String? = null
)

data class LoginRequest(
    val email: String,
    val password: String,
    @SerializedName("device_name") val deviceName: String = "android_phone",
    val name: String? = null 
)

data class LoginResponse(
    @SerializedName("token") val token: String?,
    @SerializedName("user") val user: LaravelUser? = null
)
