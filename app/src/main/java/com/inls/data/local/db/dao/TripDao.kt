package com.inls.data.local.db.dao

import androidx.room.*
import com.inls.data.local.db.entity.TripEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Trip entity
 */
@Dao
interface TripDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTrip(trip: TripEntity)
    
    @Query("SELECT * FROM inls_trips")
    suspend fun getAllTrips(): List<TripEntity>
    
    @Query("SELECT * FROM inls_trips WHERE tripId = :id")
    suspend fun getTripById(id: String): TripEntity?
    
    @Query("SELECT * FROM inls_trips WHERE unionId = :unionId")
    suspend fun getTripsByUnion(unionId: String): List<TripEntity>
    
    @Query("SELECT * FROM inls_trips WHERE driverId = :driverId")
    suspend fun getTripsByDriver(driverId: String): List<TripEntity>
    
    @Query("SELECT * FROM inls_trips WHERE customerId = :customerId")
    suspend fun getTripsByCustomer(customerId: String): List<TripEntity>
    
    @Query("SELECT * FROM inls_trips WHERE status = :status")
    suspend fun getTripsByStatus(status: String): List<TripEntity>
    
    @Query("SELECT * FROM inls_trips WHERE isActive = 1")
    fun getActiveTrips(): Flow<List<TripEntity>>
    
    @Query("UPDATE inls_trips SET status = :status, updatedAt = :timestamp WHERE tripId = :tripId")
    suspend fun updateTripStatus(tripId: String, status: String, timestamp: Long = System.currentTimeMillis())
    
    @Query("UPDATE inls_trips SET driverId = :driverId, status = 'assigned', updatedAt = :timestamp WHERE tripId = :tripId")
    suspend fun assignDriver(tripId: String, driverId: String, timestamp: Long = System.currentTimeMillis())
    
    @Query("UPDATE inls_trips SET startTime = :startTime, status = 'in_progress', updatedAt = :timestamp WHERE tripId = :tripId")
    suspend fun startTrip(tripId: String, startTime: Long = System.currentTimeMillis(), timestamp: Long = System.currentTimeMillis())
    
    @Query("UPDATE inls_trips SET endTime = :endTime, status = 'completed', updatedAt = :timestamp WHERE tripId = :tripId")
    suspend fun completeTrip(tripId: String, endTime: Long = System.currentTimeMillis(), timestamp: Long = System.currentTimeMillis())
    
    @Query("UPDATE inls_trips SET rating = :rating, updatedAt = :timestamp WHERE tripId = :tripId")
    suspend fun rateTrip(tripId: String, rating: Float, timestamp: Long = System.currentTimeMillis())
    
    @Query("DELETE FROM inls_trips WHERE tripId = :tripId")
    suspend fun deleteTrip(tripId: String)
    
    @Query("UPDATE inls_trips SET endTime = :endTime, updatedAt = :timestamp WHERE tripId = :tripId")
    suspend fun updateTripEndTime(tripId: String, endTime: Long, timestamp: Long = System.currentTimeMillis()): Int
    
    @Query("SELECT COUNT(*) FROM inls_trips WHERE status = 'in_progress'")
    suspend fun getActiveTripsCount(): Int
    
    @Query("SELECT COUNT(*) FROM inls_trips WHERE status = 'in_progress' AND unionId = :unionId")
    suspend fun getActiveTripsCountByUnion(unionId: String): Int
    
    @Query("SELECT * FROM inls_trips WHERE status = 'in_progress'")
    fun observeActiveTrips(): Flow<List<TripEntity>>
    
    @Query("SELECT * FROM inls_trips WHERE driverId = :driverId AND status = :status")
    suspend fun getTripsByDriverAndStatus(driverId: String, status: String): List<TripEntity>
}