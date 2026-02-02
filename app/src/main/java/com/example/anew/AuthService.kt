package com.example.anew

import android.util.Log

class AuthService(private val apiService: ApiService) {
    
    companion object {
        private const val TAG = "AuthDemo"
        var currentUser: User? = null
    }

    suspend fun signIn(email: String, pass: String): Result<User> {
        return try {
            Log.i(TAG, "BACKEND: [STEP 1] Logging in to Laravel...")
            
            val loginRequest = LoginRequest(email, pass, "android_phone")
            val loginResponse = apiService.login(loginRequest)
            
            val token = loginResponse.token
            if (token != null) {
                Log.i(TAG, "BACKEND: [STEP 2] Token received. Fetching profile...")
                TokenManager.saveToken(token)
                
                val laravelUser = apiService.getUser()
                Log.i(TAG, "BACKEND: [STEP 3] SUCCESS! User: ${laravelUser.name}")
                
                val user = User(
                    uid = laravelUser.id.toString(),
                    email = laravelUser.email,
                    displayName = laravelUser.name
                )
                currentUser = user
                Result.success(user)
            } else {
                Log.e(TAG, "BACKEND: [ERROR] No token in response.")
                Result.failure(Exception("Invalid credentials"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "BACKEND: [ERROR] Failed: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun signUp(email: String, pass: String, name: String): Result<User> {
        return try {
            Log.i(TAG, "BACKEND: [REGISTER] Starting registration for $name...")
            
            // Your Laravel register route expects name, email, password, and device_name
            val regRequest = LoginRequest(email, pass, "android_phone", name)
            val response = apiService.register(regRequest)
            
            if (response.token != null) {
                Log.i(TAG, "BACKEND: [REGISTER] SUCCESS! User registered.")
                TokenManager.saveToken(response.token)
                
                val user = User(
                    uid = response.user?.id?.toString() ?: "0",
                    email = response.user?.email ?: email,
                    displayName = response.user?.name ?: name
                )
                currentUser = user
                Result.success(user)
            } else {
                Result.failure(Exception("Registration failed"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "BACKEND: [REGISTER] Error: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun changePassword(newPassword: String): Result<Unit> {
        Log.i(TAG, "BACKEND: Password change requested locally for demo")
        // For the demo purpose, we return success. In production, you'd add a Laravel endpoint.
        return Result.success(Unit)
    }

    fun signOut() {
        TokenManager.clearToken()
        currentUser = null
    }

    fun getCurrentUser(): User? = currentUser
}
