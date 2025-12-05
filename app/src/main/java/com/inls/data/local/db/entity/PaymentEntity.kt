package com.inls.data.local.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity representing payments in the INLS system.
 */
@Entity(
    tableName = "inls_payments",
    indices = [
        Index(value = ["paymentId"], unique = true),
        Index(value = ["transactionId"], unique = true)
    ]
)
data class PaymentEntity(
    @PrimaryKey val paymentId: String,
    val tripId: String,
    val customerId: String,
    val driverId: String,
    val unionId: String,
    val amount: Double,
    val platformFee: Double,
    val unionFee: Double,
    val driverEarnings: Double,
    val paymentMethod: String, // "cash", "online", "wallet"
    val status: String, // "pending", "completed", "failed", "refunded"
    val transactionId: String?,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null
)
