package com.inls.data.repository

import com.inls.data.local.db.entity.DisputeEntity
import com.inls.data.local.db.dao.DisputeDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for managing Dispute entities in the INLS system.
 */
@Singleton
class DisputeRepository @Inject constructor(
    private val disputeDao: DisputeDao
) {
    /**
     * Get all disputes from the database
     */
    suspend fun getAllDisputes(): List<DisputeEntity> = withContext(Dispatchers.IO) {
        return@withContext try {
            disputeDao.getAllDisputes()
        } catch (e: Exception) {
            Timber.e(e, "Error getting all disputes")
            emptyList()
        }
    }

    /**
     * Get a dispute by its ID
     */
    suspend fun getDisputeById(id: String): DisputeEntity? = withContext(Dispatchers.IO) {
        return@withContext try {
            disputeDao.getDisputeById(id)
        } catch (e: Exception) {
            Timber.e(e, "Error getting dispute by ID: $id")
            null
        }
    }

    /**
     * Get disputes by union
     */
    suspend fun getDisputesByUnion(unionId: String): List<DisputeEntity> = withContext(Dispatchers.IO) {
        return@withContext try {
            disputeDao.getDisputesByUnion(unionId)
        } catch (e: Exception) {
            Timber.e(e, "Error getting disputes by union: $unionId")
            emptyList()
        }
    }

    /**
     * Get disputes by status
     */
    suspend fun getDisputesByStatus(status: String): List<DisputeEntity> = withContext(Dispatchers.IO) {
        return@withContext try {
            disputeDao.getDisputesByStatus(status)
        } catch (e: Exception) {
            Timber.e(e, "Error getting disputes by status: $status")
            emptyList()
        }
    }

    /**
     * Get disputes by priority
     */
    suspend fun getDisputesByPriority(priority: String): List<DisputeEntity> = withContext(Dispatchers.IO) {
        return@withContext try {
            disputeDao.getDisputesByPriority(priority)
        } catch (e: Exception) {
            Timber.e(e, "Error getting disputes by priority: $priority")
            emptyList()
        }
    }

    /**
     * Create a new dispute
     */
    suspend fun createDispute(
        tripId: String?,
        unionId: String?,
        raisedBy: String,
        raisedByRole: String,
        title: String,
        description: String,
        priority: String
    ): DisputeEntity = withContext(Dispatchers.IO) {
        val dispute = DisputeEntity(
            disputeId = UUID.randomUUID().toString(),
            tripId = tripId,
            unionId = unionId,
            raisedBy = raisedBy,
            raisedByRole = raisedByRole,
            assignedTo = null,
            title = title,
            description = description,
            status = "open",
            priority = priority,
            resolution = null
        )
        
        try {
            disputeDao.upsertDispute(dispute)
            dispute
        } catch (e: Exception) {
            Timber.e(e, "Error creating dispute")
            throw e
        }
    }

    /**
     * Update a dispute's status
     */
    suspend fun updateDisputeStatus(disputeId: String, status: String): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            disputeDao.updateDisputeStatus(disputeId, status)
            true
        } catch (e: Exception) {
            Timber.e(e, "Error updating dispute status: $disputeId to $status")
            false
        }
    }

    /**
     * Resolve a dispute
     */
    suspend fun resolveDispute(disputeId: String, resolution: String): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            disputeDao.resolveDispute(disputeId, resolution)
            true
        } catch (e: Exception) {
            Timber.e(e, "Error resolving dispute: $disputeId")
            false
        }
    }

    /**
     * Get open disputes count
     */
    suspend fun getOpenDisputesCount(): Int = withContext(Dispatchers.IO) {
        return@withContext try {
            disputeDao.getOpenDisputesCount()
        } catch (e: Exception) {
            Timber.e(e, "Error getting open disputes count")
            0
        }
    }

    /**
     * Initialize mock data for testing
     */
    suspend fun initializeMockData() = withContext(Dispatchers.IO) {
        try {
            val mockDisputes = listOf(
                DisputeEntity(
                    disputeId = "d1",
                    tripId = "t1",
                    unionId = "u1",
                    raisedBy = "c1",
                    raisedByRole = "customer",
                    assignedTo = null,
                    title = "Delayed Pickup",
                    description = "Driver was 2 hours late for pickup without notification",
                    status = "open",
                    priority = "medium",
                    resolution = null
                ),
                DisputeEntity(
                    disputeId = "d2",
                    tripId = "t3",
                    unionId = "u2",
                    raisedBy = "c3",
                    raisedByRole = "customer",
                    assignedTo = "sa1",
                    title = "Damaged Goods",
                    description = "Package arrived with visible damage to contents",
                    status = "in_progress",
                    priority = "high",
                    resolution = null
                ),
                DisputeEntity(
                    disputeId = "d3",
                    tripId = null,
                    unionId = "u3",
                    raisedBy = "ua3",
                    raisedByRole = "union_admin",
                    assignedTo = "sa1",
                    title = "Account Access Issue",
                    description = "Unable to access admin dashboard after password reset",
                    status = "open",
                    priority = "low",
                    resolution = null
                ),
                DisputeEntity(
                    disputeId = "d4",
                    tripId = "t4",
                    unionId = "u2",
                    raisedBy = "d4",
                    raisedByRole = "driver",
                    assignedTo = "ua2",
                    title = "Payment Discrepancy",
                    description = "Trip fare calculation seems incorrect, expected higher amount",
                    status = "resolved",
                    priority = "medium",
                    resolution = "Fare recalculated based on actual distance traveled. Additional amount credited to driver's account."
                ),
                DisputeEntity(
                    disputeId = "d5",
                    tripId = null,
                    unionId = "u5",
                    raisedBy = "sa1",
                    raisedByRole = "super_admin",
                    assignedTo = "sa1",
                    title = "Union Compliance Issue",
                    description = "Bangalore Truckers Association has not submitted required regulatory documents",
                    status = "open",
                    priority = "critical",
                    resolution = null
                )
            )
            
            mockDisputes.forEach { dispute ->
                disputeDao.upsertDispute(dispute)
            }
            
            Timber.d("Mock disputes initialized: ${mockDisputes.size}")
        } catch (e: Exception) {
            Timber.e(e, "Error initializing mock dispute data")
        }
    }
}