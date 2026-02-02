package com.example.anew

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ChanelViewModel(application: Application) : AndroidViewModel(application) {

    private val TAG = "ChanelDemo"
    // ROOT domain to avoid merging conflicts
    private val BASE_URL = "https://web-production-9358e.up.railway.app/"

    private val _cartItems = MutableStateFlow<Map<ProductItem, Int>>(emptyMap())
    private val _wishlistItems = MutableStateFlow<List<ProductItem>>(emptyList())
    private val _checkoutData = MutableStateFlow<CheckoutData?>(null)

    val cartItems: StateFlow<Map<ProductItem, Int>> = _cartItems.asStateFlow()
    val wishlistItems: StateFlow<List<ProductItem>> = _wishlistItems.asStateFlow()
    val checkoutData: StateFlow<CheckoutData?> = _checkoutData.asStateFlow()

    var externalProducts by mutableStateOf<List<ExternalProduct>>(emptyList())
        private set
    var isLoadingProducts by mutableStateOf(false)
        private set

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .addInterceptor { chain ->
            val requestBuilder = chain.request().newBuilder()
                .addHeader("Accept", "application/json") // MANDATORY for Sanctum
                .addHeader("X-Requested-With", "XMLHttpRequest") // Tells Laravel this is an API call
            
            TokenManager.getToken()?.let { token ->
                requestBuilder.addHeader("Authorization", "Bearer $token")
            }
            
            chain.proceed(requestBuilder.build())
        }
        .build()

    private val apiService = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)

    private val database = AppDatabase.getDatabase(application)

    init {
        loadProducts()
    }

    fun getApiService() = apiService

    private fun loadProducts() {
        viewModelScope.launch {
            isLoadingProducts = true
            try {
                // Call using absolute relative path
                val response = apiService.getProducts()
                if (response.success) {
                    externalProducts = response.data
                    updateLocalDatabase(externalProducts)
                }
            } catch (e: Exception) {
                Log.e(TAG, "BACKEND: Error fetching products: ${e.message}")
                fetchGithubFallback()
            } finally {
                isLoadingProducts = false
            }
        }
    }

    private suspend fun fetchGithubFallback() {
        val githubUrl = "https://raw.githubusercontent.com/shabeenaifthi/mobile_dev/refs/heads/main/chanel_products.json"
        try {
            val response = apiService.getExternalProducts(githubUrl)
            if (response.success) {
                externalProducts = response.data
            }
        } catch (e: Exception) {
            Log.e(TAG, "GITHUB: Error fetching products: ${e.message}")
            loadFromLocalStorage()
        }
    }

    private suspend fun updateLocalDatabase(products: List<ExternalProduct>) {
        try {
            database.productDao().clearAll()
            database.productDao().insertProducts(products)
        } catch (e: Exception) {
            Log.e(TAG, "DATABASE: Error updating local database: ${e.message}")
        }
    }

    private suspend fun loadFromLocalStorage() {
        try {
            val localData = database.productDao().getAllProductsSync()
            if (localData.isNotEmpty()) {
                externalProducts = localData
            } else {
                loadOfflineData()
            }
        } catch (e: Exception) {
            Log.e(TAG, "DATABASE: Error loading from local storage: ${e.message}")
            loadOfflineData()
        }
    }

    private fun loadOfflineData() {
        try {
            val jsonString = getApplication<Application>().assets
                .open("offline_products.json").bufferedReader().use { it.readText() }
            val response = Gson().fromJson(jsonString, ProductResponse::class.java)
            if (response.success) {
                externalProducts = response.data
            }
        } catch (e: Exception) {
            Log.e(TAG, "ASSETS: Error loading offline data: ${e.message}")
        }
    }

    // Actions
    fun addToCart(product: ProductItem) { _cartItems.update { it + (product to (it[product] ?: 0) + 1) } }
    fun updateQuantity(p: ProductItem, d: Int) { _cartItems.update { m -> m.toMutableMap().apply { val q = (this[p] ?: 0) + d; if (q <= 0) remove(p) else this[p] = q }.toMap() } }
    fun clearCart() { _cartItems.value = emptyMap() }
    fun addToWishlist(p: ProductItem) { _wishlistItems.update { if (!it.any { i -> i.name == p.name }) it + p else it } }
    fun removeFromWishlist(p: ProductItem) { _wishlistItems.update { it.filter { i -> i.name != p.name } } }
    fun moveToWishlist(p: ProductItem) { addToWishlist(p); _cartItems.update { it.toMutableMap().apply { remove(p) }.toMap() } }
    fun setCheckoutInfo(data: CheckoutData) { _checkoutData.value = data }
}
