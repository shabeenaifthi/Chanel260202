package com.example.anew

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

// Robust Generic API Response
data class ApiResponse<T>(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data") val data: T
)

@Entity(tableName = "products")
data class ExternalProduct(
    @PrimaryKey 
    @SerializedName("id")
    val id: Int,
    
    @SerializedName("name")
    val name: String,
    
    @SerializedName("description")
    val description: String?,
    
    @SerializedName("price")
    val price: Double, 
    
    @SerializedName("image")
    val imagePath: String?,
    
    @SerializedName("category")
    val category: String? = "General"
)

// Consistent naming for use in ViewModel
data class ProductResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data") val data: List<ExternalProduct>
)
