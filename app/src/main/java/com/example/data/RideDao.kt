package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RideDao {
    @Query("SELECT * FROM rides ORDER BY timestamp DESC")
    fun getAllRides(): Flow<List<Ride>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRide(ride: Ride)
    
    @Query("SELECT SUM(value) FROM rides WHERE timestamp >= :timestamp")
    fun getTotalEarningsSince(timestamp: Long): Flow<Double?>
    
    @Query("SELECT COUNT(*) FROM rides WHERE timestamp >= :timestamp")
    fun getRidesCountSince(timestamp: Long): Flow<Int>

    @Query("DELETE FROM rides WHERE id = :id")
    suspend fun deleteRideById(id: Int)
}
