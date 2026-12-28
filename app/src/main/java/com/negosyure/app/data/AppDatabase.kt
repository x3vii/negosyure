package com.negosyure.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Offline SQLite database for saved product costings.
 *
 * [getInstance] only builds the database. Run DAO calls from a coroutine on
 * `Dispatchers.IO` via `viewModelScope` or `lifecycleScope`.
 */
@Database(
    entities = [ProductCostEntity::class, IngredientEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun costingDao(): CostingDao

    companion object {
        private const val DATABASE_NAME = "negosyure_db"

        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                ).build().also { instance = it }
            }
        }
    }
}
