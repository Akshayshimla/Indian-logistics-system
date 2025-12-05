package com.inls.data.repository

import com.inls.data.local.db.entity.TripEntity
import com.inls.data.local.db.dao.TripDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for managing Trip entities in the INLS system.
 */
@Singleton
class TripRepository @Inject constructor(
    private val tripDao: TripDao
) {
    /**
     * Get all trips from the database
     */
    suspend fun getAllTrips(): List<TripEntity> = withContext(Dispatchers.IO) {
        return@withContext try {
            tripDao.getAllTrips()
        } catch (e: Exception) {
            Timber.e(e, "Error getting all trips")
            emptyList()
        }
    }

    /**
     * Get a trip by its ID
     */
    suspend fun getTripById(id: String): TripEntity? = withContext(Dispatchers.IO) {
        return@withContext try {
            tripDao.getTripById(id)
        } catch (e: Exception) {
            Timber.e(e, "Error getting trip by ID: $id")
            null
        }
    }

    /**
     * Get trips by union
     */
    suspend fun getTripsByUnion(unionId: String): List<TripEntity> = withContext(Dispatchers.IO) {
        return@withContext try {
            tripDao.getTripsByUnion(unionId)
        } catch (e: Exception) {
            Timber.e(e, "Error getting trips by union: $unionId")
            emptyList()
        }
    }

    /**
     * Get trips by status
     */
    suspend fun getTripsByStatus(status: String): List<TripEntity> = withContext(Dispatchers.IO) {
        return@withContext try {
            tripDao.getTripsByStatus(status)
        } catch (e: Exception) {
            Timber.e(e, "Error getting trips by status: $status")
            emptyList()
        }
    }

    /**
     * Update a trip's status
     */
    suspend fun updateTripStatus(tripId: String, status: String): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            tripDao.updateTripStatus(tripId, status)
            true
        } catch (e: Exception) {
            Timber.e(e, "Error updating trip status: $tripId to $status")
            false
        }
    }

    /**
     * Update a trip's end time
     */
    suspend fun updateTripEndTime(tripId: String, endTime: Long): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            tripDao.updateTripEndTime(tripId, endTime)
            true
        } catch (e: Exception) {
            Timber.e(e, "Error updating trip end time: $tripId to $endTime")
            false
        }
    }

    /**
     * Get active trips count
     */
    suspend fun getActiveTripsCount(): Int = withContext(Dispatchers.IO) {
        return@withContext try {
            tripDao.getActiveTripsCount()
        } catch (e: Exception) {
            Timber.e(e, "Error getting active trips count")
            0
        }
    }

    /**
     * Get active trips count by union
     */
    suspend fun getActiveTripsCountByUnion(unionId: String): Int = withContext(Dispatchers.IO) {
        return@withContext try {
            tripDao.getActiveTripsCountByUnion(unionId)
        } catch (e: Exception) {
            Timber.e(e, "Error getting active trips count by union: $unionId")
            0
        }
    }
    
    /**
     * Observe active trips (in_progress status) as a Flow
     */
    fun observeActiveTrips(): Flow<List<TripEntity>> {
        return tripDao.observeActiveTrips()
            .flowOn(Dispatchers.IO)
            .map { trips ->
                trips.sortedByDescending { it.startTime ?: 0 }
            }
    }
    
    /**
     * Refresh active trips from the data source
     * This is a placeholder that would typically sync with a remote data source
     */
    suspend fun refreshActiveTrips() {
        // In a real app, this would sync with a remote data source
        // For now, we'll just log that refresh was called
        Timber.d("Refreshing active trips")
    }

    /**
     * Initialize mock data for testing
     */
    suspend fun initializeMockData() = withContext(Dispatchers.IO) {
        try {
            val mockTrips = listOf(
                TripEntity(
                    tripId = "t1",
                    unionId = "u1",
                    driverId = "d1",
                    customerId = "c1",
                    shipmentId = "s1",
                    status = "in_progress",
                    startLocation = "Delhi",
                    endLocation = "Jaipur",
                    startTime = System.currentTimeMillis() - 3600000, // 1 hour ago
                    endTime = null,
                    distance = 281.0,
                    fare = 5600.0
                ),
                TripEntity(
                    tripId = "t2",
                    unionId = "u1",
                    driverId = "d2",
                    customerId = "c2",
                    shipmentId = "s2",
                    status = "in_progress",
                    startLocation = "Delhi",
                    endLocation = "Agra",
                    startTime = System.currentTimeMillis() - 7200000, // 2 hours ago
                    endTime = null,
                    distance = 233.0,
                    fare = 4800.0
                ),
                TripEntity(
                    tripId = "t3",
                    unionId = "u2",
                    driverId = "d3",
                    customerId = "c3",
                    shipmentId = "s3",
                    status = "in_progress",
                    startLocation = "Mumbai",
                    endLocation = "Pune",
                    startTime = System.currentTimeMillis() - 5400000, // 1.5 hours ago
                    endTime = null,
                    distance = 148.0,
                    fare = 3200.0
                ),
                TripEntity(
                    tripId = "t4",
                    unionId = "u2",
                    driverId = "d4",
                    customerId = "c4",
                    shipmentId = "s4",
                    status = "completed",
                    startLocation = "Mumbai",
                    endLocation = "Nashik",
                    startTime = System.currentTimeMillis() - 86400000, // 1 day ago
                    endTime = System.currentTimeMillis() - 72000000, // 20 hours ago
                    distance = 167.0,
                    fare = 3500.0,
                    rating = 4.5f
                ),
                TripEntity(
                    tripId = "t5",
                    unionId = "u4",
                    driverId = "d5",
                    customerId = "c5",
                    shipmentId = "s5",
                    status = "in_progress",
                    startLocation = "Chennai",
                    endLocation = "Bangalore",
                    startTime = System.currentTimeMillis() - 10800000, // 3 hours ago
                    endTime = null,
                    distance = 346.0,
                    fare = 7200.0
                )
            )
            
            mockTrips.forEach { trip ->
                tripDao.upsertTrip(trip)
            }
            
            Timber.d("Mock trips initialized: ${mockTrips.size}")
        } catch (e: Exception) {
            Timber.e(e, "Error initializing mock trip data")
        }
    }

    /**
     * Get completed trips for a specific driver
     */
    suspend fun getCompletedTripsForDriver(driverId: String): List<TripEntity> = withContext(Dispatchers.IO) {
        return@withContext try {
            tripDao.getTripsByDriverAndStatus(driverId, "COMPLETED")
        } catch (e: Exception) {
            Timber.e(e, "Error getting completed trips for driver: $driverId")
            emptyList()
        }
    }
    
    /**
     * Get trips by driver
     */
    suspend fun getTripsByDriver(driverId: String): List<TripEntity> = withContext(Dispatchers.IO) {
        return@withContext try {
            tripDao.getTripsByDriver(driverId)
        } catch (e: Exception) {
            Timber.e(e, "Error getting trips by driver: $driverId")
            emptyList()
        }
    }

    /**
     * Get trips by driver and status
     */
    suspend fun getTripsByDriverAndStatus(driverId: String, status: String): List<TripEntity> = withContext(Dispatchers.IO) {
        return@withContext try {
            // Filter trips by driver and status
            tripDao.getTripsByDriver(driverId).filter { it.status == status }
        } catch (e: Exception) {
            Timber.e(e, "Error getting trips by driver: $driverId and status: $status")
            emptyList()
        }
    }
}
