package com.inls.data.repository

import com.inls.data.local.db.entity.PaymentEntity
import com.inls.data.local.db.dao.PaymentDao
import com.inls.data.local.db.entity.PaymentRecordEntity
import com.inls.data.local.db.dao.PaymentRecordDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for managing Payment entities in the INLS system.
 */
@Singleton
class PaymentRepository @Inject constructor(
    private val paymentDao: PaymentDao,
    private val paymentRecordDao: PaymentRecordDao
) {
    /**
     * Get all payments from the database
     */
    suspend fun getAllPayments(): List<PaymentEntity> = withContext(Dispatchers.IO) {
        return@withContext try {
            paymentDao.getAllPayments()
        } catch (e: Exception) {
            Timber.e(e, "Error getting all payments")
            emptyList()
        }
    }

    /**
     * Get a payment by its ID
     */
    suspend fun getPaymentById(id: String): PaymentEntity? = withContext(Dispatchers.IO) {
        return@withContext try {
            paymentDao.getPaymentById(id)
        } catch (e: Exception) {
            Timber.e(e, "Error getting payment by ID: $id")
            null
        }
    }

    /**
     * Get payment by trip ID
     */
    suspend fun getPaymentByTrip(tripId: String): PaymentEntity? = withContext(Dispatchers.IO) {
        return@withContext try {
            paymentDao.getPaymentByTrip(tripId)
        } catch (e: Exception) {
            Timber.e(e, "Error getting payment by trip ID: $tripId")
            null
        }
    }

    /**
     * Get payments by union
     */
    suspend fun getPaymentsByUnion(unionId: String): List<PaymentEntity> = withContext(Dispatchers.IO) {
        return@withContext try {
            paymentDao.getPaymentsByUnion(unionId)
        } catch (e: Exception) {
            Timber.e(e, "Error getting payments by union: $unionId")
            emptyList()
        }
    }

    /**
     * Get payments by status
     */
    suspend fun getPaymentsByStatus(status: String): List<PaymentEntity> = withContext(Dispatchers.IO) {
        return@withContext try {
            paymentDao.getPaymentsByStatus(status)
        } catch (e: Exception) {
            Timber.e(e, "Error getting payments by status: $status")
            emptyList()
        }
    }

    /**
     * Update a payment's status
     */
    suspend fun updatePaymentStatus(paymentId: String, status: String): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            paymentDao.updatePaymentStatus(paymentId, status)
            true
        } catch (e: Exception) {
            Timber.e(e, "Error updating payment status: $paymentId to $status")
            false
        }
    }

    /**
     * Get total revenue for a time period
     */
    private suspend fun getTotalRevenue(startTime: Long, endTime: Long): Double = withContext(Dispatchers.IO) {
        return@withContext try {
            paymentDao.getTotalRevenue(startTime, endTime) ?: 0.0
        } catch (e: Exception) {
            Timber.e(e, "Error getting total revenue")
            0.0
        }
    }

    /**
     * Get total revenue for current month
     */
    suspend fun getCurrentMonthRevenue(): Double = withContext(Dispatchers.IO) {
        val calendar = Calendar.getInstance()
        
        // Set to first day of current month
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startTime = calendar.timeInMillis
        
        // Set to last day of current month
        calendar.add(Calendar.MONTH, 1)
        calendar.add(Calendar.DAY_OF_MONTH, -1)
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val endTime = calendar.timeInMillis
        
        return@withContext getTotalRevenue(startTime, endTime)
    }

    /**
     * Get total revenue by union for a time period
     */
    suspend fun getTotalRevenueByUnion(unionId: String, startTime: Long, endTime: Long): Double = withContext(Dispatchers.IO) {
        return@withContext try {
            paymentDao.getTotalRevenueByUnion(unionId, startTime, endTime) ?: 0.0
        } catch (e: Exception) {
            Timber.e(e, "Error getting total revenue by union: $unionId")
            0.0
        }
    }

    /**
     * Get payment records for a specific driver
     */
    suspend fun getPaymentRecordsForDriver(driverId: String): List<PaymentRecordEntity> = withContext(Dispatchers.IO) {
        return@withContext try {
            paymentRecordDao.getPaymentsByUser(driverId).first()
        } catch (e: Exception) {
            Timber.e(e, "Error getting payment records for driver: $driverId")
            emptyList()
        }
    }

    /**
     * Initialize mock data for testing
     */
    suspend fun initializeMockData() = withContext(Dispatchers.IO) {
        try {
            val calendar = Calendar.getInstance()
            val currentTime = calendar.timeInMillis
            
            // Set to first day of current month
            calendar.set(Calendar.DAY_OF_MONTH, 1)
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            val startOfMonth = calendar.timeInMillis
            
            val mockPayments = listOf(
                PaymentEntity(
                    paymentId = "p1",
                    tripId = "t1",
                    customerId = "c1",
                    driverId = "d1",
                    unionId = "u1",
                    amount = 5600.0,
                    platformFee = 560.0,
                    unionFee = 280.0,
                    driverEarnings = 4760.0,
                    paymentMethod = "online",
                    status = "pending",
                    transactionId = "tx123456",
                    createdAt = currentTime - 3600000 // 1 hour ago
                ),
                PaymentEntity(
                    paymentId = "p2",
                    tripId = "t2",
                    customerId = "c2",
                    driverId = "d2",
                    unionId = "u1",
                    amount = 4800.0,
                    platformFee = 480.0,
                    unionFee = 240.0,
                    driverEarnings = 4080.0,
                    paymentMethod = "online",
                    status = "completed",
                    transactionId = "tx234567",
                    createdAt = startOfMonth + 86400000, // Day 2 of month
                    completedAt = startOfMonth + 86400000 + 3600000 // 1 hour after creation
                ),
                PaymentEntity(
                    paymentId = "p3",
                    tripId = "t3",
                    customerId = "c3",
                    driverId = "d3",
                    unionId = "u2",
                    amount = 3200.0,
                    platformFee = 320.0,
                    unionFee = 160.0,
                    driverEarnings = 2720.0,
                    paymentMethod = "cash",
                    status = "completed",
                    transactionId = null,
                    createdAt = startOfMonth + 172800000, // Day 3 of month
                    completedAt = startOfMonth + 172800000 // Same time as creation (cash)
                ),
                PaymentEntity(
                    paymentId = "p4",
                    tripId = "t4",
                    customerId = "c4",
                    driverId = "d4",
                    unionId = "u2",
                    amount = 3500.0,
                    platformFee = 350.0,
                    unionFee = 175.0,
                    driverEarnings = 2975.0,
                    paymentMethod = "wallet",
                    status = "completed",
                    transactionId = "tx345678",
                    createdAt = startOfMonth + 259200000, // Day 4 of month
                    completedAt = startOfMonth + 259200000 + 1800000 // 30 minutes after creation
                ),
                PaymentEntity(
                    paymentId = "p5",
                    tripId = "t5",
                    customerId = "c5",
                    driverId = "d5",
                    unionId = "u4",
                    amount = 7200.0,
                    platformFee = 720.0,
                    unionFee = 360.0,
                    driverEarnings = 6120.0,
                    paymentMethod = "online",
                    status = "pending",
                    transactionId = "tx456789",
                    createdAt = currentTime - 10800000 // 3 hours ago
                )
            )
            
            mockPayments.forEach { payment ->
                paymentDao.upsertPayment(payment)
            }
            
            Timber.d("Mock payments initialized: ${mockPayments.size}")
        } catch (e: Exception) {
            Timber.e(e, "Error initializing mock payment data")
        }
    }
}
