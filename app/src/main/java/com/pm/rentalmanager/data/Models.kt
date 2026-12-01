package com.pm.rentalmanager.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rentals")
data class Rental(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerName: String,
    val phone: String,
    val address: String,
    val startDate: String,
    val days: Int,
    val returnDate: String,
    val vesselQty: Int,
    val chairQty: Int,
    val status: String = "ACTIVE",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "inventory")
data class Inventory(
    @PrimaryKey val id: Int = 1,
    val totalVessels: Int = 100,
    val totalChairs: Int = 100
)
