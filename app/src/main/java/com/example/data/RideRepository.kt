package com.example.data

import kotlinx.coroutines.flow.Flow

class RideRepository(private val rideDao: RideDao) {
    val allRides: Flow<List<Ride>> = rideDao.getAllRides()

    fun getTotalEarningsSince(timestamp: Long): Flow<Double?> {
        return rideDao.getTotalEarningsSince(timestamp)
    }

    fun getRidesCountSince(timestamp: Long): Flow<Int> {
        return rideDao.getRidesCountSince(timestamp)
    }

    suspend fun insert(ride: Ride) {
        rideDao.insertRide(ride)
    }

    suspend fun deleteById(id: Int) {
        rideDao.deleteRideById(id)
    }
}
