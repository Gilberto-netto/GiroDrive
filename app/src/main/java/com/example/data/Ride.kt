package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rides")
data class Ride(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String, // Confort, X, Black, etc.
    val rideType: String, // Normal, Dinamica
    val period: String, // Manha, Tarde, Noite, Madrugada
    val value: Double,
    val distanceKm: Double,
    val durationMinutes: Double,
    val valuePerKm: Double,
    val valuePerMinute: Double,
    val fuelType: String,
    val fuelPrice: Double,
    val vehicleConsumption: Double,
    val displacementCost: Double,
    val status: String, // Boa, Viavel, Ruim
    val timestamp: Long = System.currentTimeMillis()
)
