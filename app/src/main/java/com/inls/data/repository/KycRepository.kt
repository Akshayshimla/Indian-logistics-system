package com.inls.data.repository

import com.inls.data.model.KycRecord
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for KYC (Know Your Customer) related operations
 */
interface KycRepository {
    
    /**
     * Get KYC record for a specific user
     * @param userId The ID of the user
     * @return The KYC record or null if not found
     */
    suspend fun getKycRecordForUser(userId: String): KycRecord?
    
    /**
     * Get KYC record by ID
     * @param kycId The ID of the KYC record
     * @return The KYC record or null if not found
     */
    suspend fun getKycRecordById(kycId: String): KycRecord?
    
    /**
     * Save or update a KYC record
     * @param kycRecord The KYC record to save or update
     */
    suspend fun saveKycRecord(kycRecord: KycRecord)
    
    /**
     * Delete a KYC record
     * @param kycId The ID of the KYC record to delete
     */
    suspend fun deleteKycRecord(kycId: String)
    
    /**
     * Get all KYC records
     * @return List of all KYC records
     */
    suspend fun getAllKycRecords(): List<KycRecord>
    
    /**
     * Get all pending KYC records
     * @return List of all pending KYC records
     */
    suspend fun getPendingKycRecords(): List<KycRecord>
    
    /**
     * Get KYC status for a specific user as a Flow
     * @param userId The ID of the user
     * @return Flow of KYC status
     */
    fun getKycStatusFlow(userId: String): Flow<String>
    
    /**
     * Approve a KYC record
     * @param kycId The ID of the KYC record to approve
     */
    suspend fun approveKycRecord(kycId: String)
    
    /**
     * Reject a KYC record
     * @param kycId The ID of the KYC record to reject
     * @param reason The reason for rejection
     */
    suspend fun rejectKycRecord(kycId: String, reason: String)
}
