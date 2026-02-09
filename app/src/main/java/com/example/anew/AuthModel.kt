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
    val name: String? = null,
    @SerializedName("password_confirmation") val passwordConfirmation: String? = null
)

data class LoginResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data") val data: AuthData? = null,
    @SerializedName("message") val message: String? = null
)

data class AuthData(
    @SerializedName("user") val user: LaravelUser,
    @SerializedName("token") val token: String
)

data class LogoutResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String
)
