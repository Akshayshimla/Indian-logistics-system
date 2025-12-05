package com.inls.data.model

/**
 * Data class representing a trip
 */
data class Trip(
    val tripId: String,
    val driverId: String?,
    val customerId: String,
    val shipmentId: String,
    val pickupLocation: String,
    val dropLocation: String,
    val pickupTime: Long,
    val estimatedDeliveryTime: Long,
    val actualDeliveryTime: Long? = null,
    val distance: Double,
    val fare: Double,
    val status: String, // PENDING, ASSIGNED, IN_PROGRESS, COMPLETED, CANCELLED
    val createdAt: Long,
    val updatedAt: Long,
    val notes: String? = null,
    val rating: Float? = null,
    val feedback: String? = null,
    
    // Additional fields to match ViewModel expectations
    val originAddress: String = pickupLocation,
    val destinationAddress: String = dropLocation,
    val dropoffLocation: String = dropLocation,
    val startTime: Long = pickupTime,
    val endTime: Long? = actualDeliveryTime
)
