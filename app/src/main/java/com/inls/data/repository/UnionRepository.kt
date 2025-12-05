package com.inls.data.repository

import com.inls.data.local.db.entity.UnionEntity
import com.inls.data.local.db.dao.UnionDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for managing Union entities in the INLS system.
 */
@Singleton
class UnionRepository @Inject constructor(
    private val unionDao: UnionDao
) {
    /**
     * Get all unions from the database
     */
    suspend fun getAllUnions(): List<UnionEntity> = withContext(Dispatchers.IO) {
        return@withContext try {
            unionDao.getAllUnions()
        } catch (e: Exception) {
            Timber.e(e, "Error getting all unions")
            emptyList()
        }
    }

    /**
     * Get a union by its ID
     */
    suspend fun getUnionById(id: String): UnionEntity? = withContext(Dispatchers.IO) {
        return@withContext try {
            unionDao.getUnionById(id)
        } catch (e: Exception) {
            Timber.e(e, "Error getting union by ID: $id")
            null
        }
    }

    /**
     * Get unions by status
     */
    suspend fun getUnionsByStatus(status: String): List<UnionEntity> = withContext(Dispatchers.IO) {
        return@withContext try {
            unionDao.getUnionsByStatus(status)
        } catch (e: Exception) {
            Timber.e(e, "Error getting unions by status: $status")
            emptyList()
        }
    }

    /**
     * Search unions by name or registration ID
     */
    suspend fun searchUnions(query: String): List<UnionEntity> = withContext(Dispatchers.IO) {
        return@withContext try {
            unionDao.searchUnions(query)
        } catch (e: Exception) {
            Timber.e(e, "Error searching unions with query: $query")
            emptyList()
        }
    }

    /**
     * Create a new union
     */
    suspend fun createUnion(
        name: String,
        adminName: String,
        contactNumber: String,
        email: String,
        registrationId: String,
        region: String,
        address: String,
        city: String,
        state: String,
        description: String? = null
    ): UnionEntity = withContext(Dispatchers.IO) {
        val union = UnionEntity(
            unionId = UUID.randomUUID().toString(),
            name = name,
            adminName = adminName,
            contactNumber = contactNumber,
            email = email,
            registrationId = registrationId,
            region = region,
            address = address,
            city = city,
            state = state,
            description = description,
            status = "pending",
            memberCount = 0,
            activeTrips = 0,
            isActive = true
        )
        
        try {
            unionDao.upsertUnion(union)
            union
        } catch (e: Exception) {
            Timber.e(e, "Error creating union")
            throw e
        }
    }

    /**
     * Update a union's status
     */
    suspend fun updateUnionStatus(unionId: String, status: String): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            unionDao.updateUnionStatus(unionId, status)
            true
        } catch (e: Exception) {
            Timber.e(e, "Error updating union status: $unionId to $status")
            false
        }
    }

    /**
     * Delete a union
     */
    suspend fun deleteUnion(unionId: String): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            unionDao.deleteUnion(unionId)
            true
        } catch (e: Exception) {
            Timber.e(e, "Error deleting union: $unionId")
            false
        }
    }

    /**
     * Get union counts
     */
    suspend fun getUnionCount(): Int = withContext(Dispatchers.IO) {
        return@withContext try {
            unionDao.getUnionCount()
        } catch (e: Exception) {
            Timber.e(e, "Error getting union count")
            0
        }
    }

    /**
     * Get the count of unions with pending status
     */
    suspend fun getPendingUnionsCount(): Int = withContext(Dispatchers.IO) {
        return@withContext try {
            unionDao.getUnionCountByStatus("pending")
        } catch (e: Exception) {
            Timber.e(e, "Error getting pending unions count")
            0
        }
    }

    /**
     * Initialize mock data for testing
     */
    suspend fun initializeMockData() = withContext(Dispatchers.IO) {
        try {
            val mockUnions = listOf(
                UnionEntity(
                    unionId = "u1",
                    name = "Delhi Truck Union",
                    adminName = "Rajesh Kumar",
                    contactNumber = "+911234567890",
                    email = "delhi.union@inls.com",
                    registrationId = "DTU12345",
                    region = "Delhi NCR",
                    status = "approved",
                    memberCount = 45,
                    activeTrips = 12,
                    isActive = true,
                    address = "Delhi, India",
                    city = "Delhi",
                    state = "Delhi"
                ),
                UnionEntity(
                    unionId = "u2",
                    name = "Mumbai Transport Association",
                    adminName = "Suresh Patel",
                    contactNumber = "+912234567890",
                    email = "mumbai.transport@inls.com",
                    registrationId = "MTA67890",
                    region = "Mumbai",
                    status = "approved",
                    memberCount = 78,
                    activeTrips = 23,
                    isActive = true,
                    address = "Mumbai, India",
                    city = "Mumbai",
                    state = "Maharashtra"
                ),
                UnionEntity(
                    unionId = "u3",
                    name = "Kolkata Logistics Group",
                    adminName = "Amit Banerjee",
                    contactNumber = "+913334567890",
                    email = "kolkata.logistics@inls.com",
                    registrationId = "KLG54321",
                    region = "West Bengal",
                    status = "pending",
                    memberCount = 32,
                    activeTrips = 0,
                    isActive = true,
                    address = "Kolkata, India",
                    city = "Kolkata",
                    state = "West Bengal"
                ),
                UnionEntity(
                    unionId = "u4",
                    name = "Chennai Carriers Collective",
                    adminName = "Venkat Raman",
                    contactNumber = "+914434567890",
                    email = "chennai.carriers@inls.com",
                    registrationId = "CCC98765",
                    region = "Tamil Nadu",
                    status = "approved",
                    memberCount = 56,
                    activeTrips = 18,
                    isActive = true,
                    address = "Chennai, India",
                    city = "Chennai",
                    state = "Tamil Nadu"
                ),
                UnionEntity(
                    unionId = "u5",
                    name = "Bangalore Truckers Association",
                    adminName = "Kiran Reddy",
                    contactNumber = "+918034567890",
                    email = "bangalore.truckers@inls.com",
                    registrationId = "BTA24680",
                    region = "Karnataka",
                    status = "suspended",
                    memberCount = 41,
                    activeTrips = 0,
                    isActive = false,
                    address = "Bangalore, India",
                    city = "Bangalore",
                    state = "Karnataka"
                )
            )
            
            mockUnions.forEach { union ->
                unionDao.upsertUnion(union)
            }
            
            Timber.d("Mock unions initialized: ${mockUnions.size}")
        } catch (e: Exception) {
            Timber.e(e, "Error initializing mock union data")
        }
    }
}