package com.inls.data.local.db.dao

import androidx.room.*
import com.inls.data.local.db.entity.PaymentRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentRecordDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPaymentRecord(payment: PaymentRecordEntity)

    @Query("SELECT * FROM inls_payment_records WHERE paidByUserId = :userId AND tripId = :tripId")
    fun getPaymentsByUserAndTrip(userId: String, tripId: String): Flow<List<PaymentRecordEntity>>

    @Query("SELECT * FROM inls_payment_records WHERE status = :status")
    fun getPaymentsByStatus(status: String): Flow<List<PaymentRecordEntity>>
    
    @Query("SELECT * FROM inls_payment_records WHERE tripId = :tripId")
    fun getPaymentsByTrip(tripId: String): Flow<List<PaymentRecordEntity>>
    
    @Query("SELECT * FROM inls_payment_records WHERE paidByUserId = :userId")
    fun getPaymentsByUser(userId: String): Flow<List<PaymentRecordEntity>>
    
    @Query("SELECT * FROM inls_payment_records WHERE paymentId = :paymentId")
    suspend fun getPaymentById(paymentId: String): PaymentRecordEntity?
    
    @Query("UPDATE inls_payment_records SET status = :status WHERE paymentId = :paymentId")
    suspend fun updatePaymentStatus(paymentId: String, status: String)
    
    @Query("DELETE FROM inls_payment_records WHERE paymentId = :paymentId")
    suspend fun deletePaymentRecord(paymentId: String)
}