package com.inls.data.repository.impl

import com.inls.data.model.KycRecord
import com.inls.data.repository.KycRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of KycRepository
 */
@Singleton
class KycRepositoryImpl @Inject constructor() : KycRepository {
    
    private val kycRecords = mutableListOf<KycRecord>()
    private val kycStatusFlows = mutableMapOf<String, MutableStateFlow<String>>()
    
    init {
        // Initialize with sample data for development
        val driverId = "driver_1"
        val kycRecord = KycRecord(
            kycId = "kyc_1",
            userId = driverId,
            status = "PENDING",
            idProofUrl = "https://example.com/id_proof_123.jpg",
            addressProofUrl = "https://example.com/address_proof_123.jpg",
            driverLicenseUrl = "https://example.com/driver_license_123.jpg",
            vehicleRegistrationUrl = "https://example.com/vehicle_reg_123.jpg",
            submittedAt = System.currentTimeMillis() - 86400000, // 1 day ago
            updatedAt = System.currentTimeMillis() - 86400000
        )
        
        kycRecords.add(kycRecord)
        kycStatusFlows[driverId] = MutableStateFlow(kycRecord.status)
    }
    
    override suspend fun getKycRecordForUser(userId: String): KycRecord? {
        return kycRecords.find { it.userId == userId }
    }
    
    override suspend fun getKycRecordById(kycId: String): KycRecord? {
        return kycRecords.find { it.kycId == kycId }
    }
    
    override suspend fun saveKycRecord(kycRecord: KycRecord) {
        val index = kycRecords.indexOfFirst { it.kycId == kycRecord.kycId }
        
        if (index != -1) {
            // Update existing record
            kycRecords[index] = kycRecord
        } else {
            // Add new record
            kycRecords.add(kycRecord)
        }
        
        // Update status flow
        updateKycStatusFlow(kycRecord.userId, kycRecord.status)
    }
    
    override suspend fun deleteKycRecord(kycId: String) {
        val record = kycRecords.find { it.kycId == kycId }
        if (record != null) {
            kycRecords.removeIf { it.kycId == kycId }
            
            // Update status flow
            updateKycStatusFlow(record.userId, "NOT_SUBMITTED")
        }
    }
    
    override suspend fun getAllKycRecords(): List<KycRecord> {
        return kycRecords.toList()
    }
    
    override suspend fun getPendingKycRecords(): List<KycRecord> {
        return kycRecords.filter { it.status == "PENDING" }
    }
    
    override fun getKycStatusFlow(userId: String): Flow<String> {
        val flow = kycStatusFlows[userId] ?: MutableStateFlow("NOT_SUBMITTED")
        kycStatusFlows[userId] = flow
        return flow
    }
    
    override suspend fun approveKycRecord(kycId: String) {
        val index = kycRecords.indexOfFirst { it.kycId == kycId }
        
        if (index != -1) {
            val record = kycRecords[index]
            val updatedRecord = record.copy(
                status = "APPROVED",
                updatedAt = System.currentTimeMillis(),
                verifiedAt = System.currentTimeMillis()
            )
            
            kycRecords[index] = updatedRecord
            
            // Update status flow
            updateKycStatusFlow(record.userId, "APPROVED")
        }
    }
    
    override suspend fun rejectKycRecord(kycId: String, reason: String) {
        val index = kycRecords.indexOfFirst { it.kycId == kycId }
        
        if (index != -1) {
            val record = kycRecords[index]
            val updatedRecord = record.copy(
                status = "REJECTED",
                updatedAt = System.currentTimeMillis(),
                rejectionReason = reason
            )
            
            kycRecords[index] = updatedRecord
            
            // Update status flow
            updateKycStatusFlow(record.userId, "REJECTED")
        }
    }
    
    private fun updateKycStatusFlow(userId: String, status: String) {
        val flow = kycStatusFlows[userId] ?: MutableStateFlow(status)
        flow.value = status
        kycStatusFlows[userId] = flow
    }
}
