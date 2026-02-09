package com.example.anew

import android.content.Context
import android.content.SharedPreferences

object TokenManager {
    private const val PREF_NAME = "ChanelPrefs"
    private const val KEY_TOKEN = "auth_token"
    private const val KEY_USER_NAME = "user_name"
    private const val KEY_USER_EMAIL = "user_email"
    private var sharedPreferences: SharedPreferences? = null

    // Initialize the manager with context (called from MainActivity)
    fun init(context: Context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun saveToken(newToken: String) {
        sharedPreferences?.edit()?.putString(KEY_TOKEN, newToken)?.apply()
    }

    fun getToken(): String? {
        return sharedPreferences?.getString(KEY_TOKEN, null)
    }

    fun saveUserDetails(name: String, email: String) {
        sharedPreferences?.edit()?.apply {
            putString(KEY_USER_NAME, name)
            putString(KEY_USER_EMAIL, email)
        }?.apply()
    }

    fun getUserName(): String? {
        return sharedPreferences?.getString(KEY_USER_NAME, null)
    }

    fun getUserEmail(): String? {
        return sharedPreferences?.getString(KEY_USER_EMAIL, null)
    }

    fun clearAll() {
        sharedPreferences?.edit()?.clear()?.apply()
    }

    fun clearToken() {
        sharedPreferences?.edit()?.remove(KEY_TOKEN)?.apply()
    }
}
