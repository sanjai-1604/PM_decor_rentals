package com.pm.rentalmanager.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface RentalDao {
    @Query("SELECT * FROM rentals ORDER BY id DESC")
    fun all(): Flow<List<Rental>>

    @Insert
    suspend fun insert(rental: Rental)

    @Query("UPDATE rentals SET status='RETURNED' WHERE id=:id")
    suspend fun markReturned(id: Long)
}

@Dao
interface InventoryDao {
    @Query("SELECT * FROM inventory WHERE id=1")
    fun get(): Flow<Inventory?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(inventory: Inventory)
}
