package com.example.anew

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

class AuthService(private val apiService: ApiService) {
    
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()

    companion object {
        private const val TAG = "AuthService"
        private var _currentUser: User? = null

        var currentUser: User?
            get() {
                if (_currentUser == null) {
                    val name = TokenManager.getUserName()
                    val email = TokenManager.getUserEmail()
                    if (name != null && email != null) {
                        _currentUser = User(uid = "restored", email = email, displayName = name)
                    }
                }
                return _currentUser
            }
            set(value) {
                _currentUser = value
            }
    }

    /**
     * Firebase Login (Fireframe)
     */
    suspend fun signInWithFirebase(email: String, pass: String): Result<User> {
        return try {
            Log.i(TAG, "🔥 [FIREBASE] Attempting login for: $email")
            val authResult = firebaseAuth.signInWithEmailAndPassword(email, pass).await()
            val firebaseUser = authResult.user
            
            if (firebaseUser != null) {
                Log.i(TAG, "✅ [FIREBASE] Login successful!")
                val user = User(
                    uid = firebaseUser.uid,
                    email = firebaseUser.email ?: email,
                    displayName = firebaseUser.displayName ?: email.substringBefore("@")
                )
                // Optionally save locally if you want to persist across app restarts
                TokenManager.saveUserDetails(user.displayName ?: "", user.email)
                currentUser = user
                Result.success(user)
            } else {
                Result.failure(Exception("Firebase user is null"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ [FIREBASE] Error: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun signIn(email: String, pass: String): Result<User> {
        return try {
            Log.i(TAG, "🚀 [AUTH] Attempting Laravel login for: $email")
            
            val loginRequest = LoginRequest(email, pass, "android_phone")
            val response = apiService.login(loginRequest)
            
            if (response.success && response.data != null) {
                Log.i(TAG, "✅ [AUTH] Laravel Login successful!")
                TokenManager.saveToken(response.data.token)
                TokenManager.saveUserDetails(response.data.user.name, response.data.user.email)
                
                val user = User(
                    uid = response.data.user.id.toString(),
                    email = response.data.user.email,
                    displayName = response.data.user.name
                )
                currentUser = user
                Result.success(user)
            } else {
                Log.e(TAG, "❌ [AUTH] Login failed: Success flag false")
                Result.failure(Exception("Invalid credentials"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "⚠️ [AUTH] Error during Laravel signIn: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun signUp(email: String, pass: String, name: String): Result<User> {
        return try {
            Log.i(TAG, "📝 [AUTH] Registering new user: $name")
            val regRequest = LoginRequest(email, pass, "android_phone", name, passwordConfirmation = pass)
            val response = apiService.register(regRequest)
            
            if (response.success && response.data != null) {
                Log.i(TAG, "🎉 [AUTH] Registration complete")
                TokenManager.saveToken(response.data.token)
                TokenManager.saveUserDetails(response.data.user.name, response.data.user.email)
                
                val user = User(
                    uid = response.data.user.id.toString(),
                    email = response.data.user.email,
                    displayName = response.data.user.name
                )
                currentUser = user
                Result.success(user)
            } else {
                Result.failure(Exception("Registration failed"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "⚠️ [AUTH] Error during signUp: ${e.message}")
            Result.failure(e)
        }
    }

    fun updateLocalProfile(name: String, email: String) {
        Log.i(TAG, "💾 [AUTH] Persisting profile changes: $name")
        TokenManager.saveUserDetails(name, email)
        currentUser = currentUser?.copy(displayName = name, email = email)
    }

    suspend fun changePassword(newPassword: String): Result<Unit> {
        return Result.success(Unit)
    }

    suspend fun signOut(): Result<Unit> {
        return try {
            Log.i(TAG, "👋 [AUTH] Signing out...")
            // Sign out from Firebase if logged in
            firebaseAuth.signOut()
            
            // Sign out from Laravel
            val response = apiService.logout()
            if (response.success) {
                TokenManager.clearAll()
                currentUser = null
                Result.success(Unit)
            } else {
                Result.failure(Exception("Logout failed"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "⚠️ [AUTH] Error during signOut: ${e.message}")
            TokenManager.clearAll()
            currentUser = null
            Result.failure(e)
        }
    }

    fun getCurrentUser(): User? = currentUser
}
