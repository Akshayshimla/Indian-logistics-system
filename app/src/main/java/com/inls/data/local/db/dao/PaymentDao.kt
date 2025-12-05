package com.inls.data.local.db.dao

import androidx.room.*
import com.inls.data.local.db.entity.PaymentEntity

/**
 * Data Access Object for Payment entity
 */
@Dao
interface PaymentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPayment(payment: PaymentEntity)
    
    @Query("SELECT * FROM inls_payments")
    suspend fun getAllPayments(): List<PaymentEntity>
    
    @Query("SELECT * FROM inls_payments WHERE paymentId = :id")
    suspend fun getPaymentById(id: String): PaymentEntity?
    
    @Query("SELECT * FROM inls_payments WHERE tripId = :tripId")
    suspend fun getPaymentByTrip(tripId: String): PaymentEntity?
    
    @Query("SELECT * FROM inls_payments WHERE unionId = :unionId")
    suspend fun getPaymentsByUnion(unionId: String): List<PaymentEntity>
    
    @Query("SELECT * FROM inls_payments WHERE status = :status")
    suspend fun getPaymentsByStatus(status: String): List<PaymentEntity>
    
    @Query("UPDATE inls_payments SET status = :status, updatedAt = :timestamp WHERE paymentId = :paymentId")
    suspend fun updatePaymentStatus(paymentId: String, status: String, timestamp: Long = System.currentTimeMillis())
    
    @Query("UPDATE inls_payments SET transactionId = :transactionId, status = 'completed', completedAt = :timestamp, updatedAt = :timestamp WHERE paymentId = :paymentId")
    suspend fun completePayment(paymentId: String, transactionId: String, timestamp: Long = System.currentTimeMillis())
    
    @Query("DELETE FROM inls_payments WHERE paymentId = :paymentId")
    suspend fun deletePayment(paymentId: String)
    
    @Query("SELECT SUM(amount) FROM inls_payments WHERE status = 'completed' AND completedAt BETWEEN :startTime AND :endTime")
    suspend fun getTotalRevenue(startTime: Long, endTime: Long): Double?
    
    @Query("SELECT SUM(amount) FROM inls_payments WHERE status = 'completed' AND unionId = :unionId AND completedAt BETWEEN :startTime AND :endTime")
    suspend fun getTotalRevenueByUnion(unionId: String, startTime: Long, endTime: Long): Double?
}
