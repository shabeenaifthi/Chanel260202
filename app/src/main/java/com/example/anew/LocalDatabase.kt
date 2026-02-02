package com.example.anew

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM products")
    fun getAllProducts(): Flow<List<ExternalProduct>>

    @Query("SELECT * FROM products")
    suspend fun getAllProductsSync(): List<ExternalProduct>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<ExternalProduct>)

    @Query("DELETE FROM products")
    suspend fun clearAll()
}

// Increased version to 2 because ExternalProduct schema changed
@Database(entities = [ExternalProduct::class], version = 2)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "chanel_database"
                )
                .fallbackToDestructiveMigration() // Automatically recreates database if schema changes
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
