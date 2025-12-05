package com.inls.data.local.db.dao

import androidx.room.*
import com.inls.data.local.db.entity.DisputeEntity

/**
 * Data Access Object for Dispute entity
 */
@Dao
interface DisputeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDispute(dispute: DisputeEntity)
    
    @Query("SELECT * FROM inls_disputes")
    suspend fun getAllDisputes(): List<DisputeEntity>
    
    @Query("SELECT * FROM inls_disputes WHERE disputeId = :id")
    suspend fun getDisputeById(id: String): DisputeEntity?
    
    @Query("SELECT * FROM inls_disputes WHERE unionId = :unionId")
    suspend fun getDisputesByUnion(unionId: String): List<DisputeEntity>
    
    @Query("SELECT * FROM inls_disputes WHERE status = :status")
    suspend fun getDisputesByStatus(status: String): List<DisputeEntity>
    
    @Query("SELECT * FROM inls_disputes WHERE priority = :priority")
    suspend fun getDisputesByPriority(priority: String): List<DisputeEntity>
    
    @Query("UPDATE inls_disputes SET status = :status, updatedAt = :timestamp WHERE disputeId = :disputeId")
    suspend fun updateDisputeStatus(disputeId: String, status: String, timestamp: Long = System.currentTimeMillis())
    
    @Query("UPDATE inls_disputes SET assignedTo = :assignedTo, status = :status, updatedAt = :timestamp WHERE disputeId = :disputeId")
    suspend fun assignDispute(disputeId: String, assignedTo: String, status: String, timestamp: Long = System.currentTimeMillis())
    
    @Query("UPDATE inls_disputes SET resolution = :resolution, status = 'resolved', resolvedAt = :timestamp, updatedAt = :timestamp WHERE disputeId = :disputeId")
    suspend fun resolveDispute(disputeId: String, resolution: String, timestamp: Long = System.currentTimeMillis())
    
    @Query("DELETE FROM inls_disputes WHERE disputeId = :disputeId")
    suspend fun deleteDispute(disputeId: String)
    
    @Query("SELECT COUNT(*) FROM inls_disputes WHERE status = 'open'")
    suspend fun getOpenDisputesCount(): Int
}