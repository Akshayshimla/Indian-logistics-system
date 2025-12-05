package com.inls.data.model

/**
 * Model class representing a payment record for UI display
 */
data class PaymentRecord(
    val paymentId: String,
    val paidByUserId: String?,
    val tripId: String?,
    val shipmentId: String?,
    val amount: Double,
    val paymentMode: String,
    val gateway: String?,
    val transactionId: String?,
    val timestamp: Long,
    val status: String
)
