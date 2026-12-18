package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.ExpenseEntity
import com.example.data.model.OrderEntity
import com.example.data.model.ProductEntity

@Database(
    entities = [ProductEntity::class, OrderEntity::class, ExpenseEntity::class],
    version = 1,
    exportSchema = false
)
abstract class BakeryDatabase : RoomDatabase() {
    abstract fun bakeryDao(): BakeryDao

    companion object {
        @Volatile
        private var INSTANCE: BakeryDatabase? = null

        fun getInstance(context: Context): BakeryDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BakeryDatabase::class.java,
                    "poonam_cake_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
