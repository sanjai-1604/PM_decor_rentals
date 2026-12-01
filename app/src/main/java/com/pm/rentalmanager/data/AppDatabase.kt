package com.pm.rentalmanager.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities=[Rental::class, Inventory::class], version=1, exportSchema=false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun rentalDao(): RentalDao
    abstract fun inventoryDao(): InventoryDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        fun get(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "pm_rental.db"
                ).build().also { INSTANCE = it }
            }
    }
}
