package com.example.ecommerceapp.data.repository

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.ecommerceapp.data.local.CartDao
import com.example.ecommerceapp.data.model.CartEntity

@Database(entities = [CartEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun cartDao(): CartDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val migration1To2 = object : Migration(1, 2) {
                    override fun migrate(database: SupportSQLiteDatabase) {
                        // Define schema changes here, e.g. adding a new column
                        database.execSQL("ALTER TABLE cart_items ADD COLUMN quantity INTEGER NOT NULL DEFAULT 1")
                    }
                }

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ecommerce_database"
                )
                    .addMigrations(migration1To2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
