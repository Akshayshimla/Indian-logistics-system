package com.inls.data.local.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Stores completed payments made by customers or unions, including UPI and card transactions.
 */
@Entity(
    tableName = "inls_payment_records",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class, 
            parentColumns = ["userId"], 
            childColumns = ["paidByUserId"], 
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = ShipmentEntity::class,
            parentColumns = ["shipmentId"], 
            childColumns = ["shipmentId"], 
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("paidByUserId"), 
        Index("shipmentId"),
        Index(value = ["paymentId"], unique = true),
        Index(value = ["transactionId"], unique = true)
    ]
)
data class PaymentRecordEntity(
    @PrimaryKey val paymentId: String,
    val paidByUserId: String?,
    val tripId: String?, // Added for earnings tracking
    val shipmentId: String?,
    val amount: Double,
    val paymentMode: String, // upi, card, netbanking, cash
    val gateway: String?, // Razorpay, PhonePe, etc.
    val transactionId: String?,
    val timestamp: Long = System.currentTimeMillis(), // Renamed from paymentTime for consistency
    val status: String = "SUCCESS" // SUCCESS, FAILED, PENDING
)
