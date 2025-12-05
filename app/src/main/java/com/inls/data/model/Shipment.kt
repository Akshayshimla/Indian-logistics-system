package com.inls.data.model

/**
 * Data class representing a shipment
 */
data class Shipment(
    val shipmentId: String,
    val customerId: String,
    val unionId: String,
    val pickupLocation: String,
    val dropLocation: String,
    val shipmentType: String, // FRAGILE, PERISHABLE, STANDARD, HEAVY, etc.
    val weight: Double,
    val volume: Double? = null,
    val specialInstructions: String? = null,
    val status: String, // PENDING, ASSIGNED, IN_TRANSIT, DELIVERED, CANCELLED
    val createdAt: Long,
    val updatedAt: Long,
    val scheduledPickupTime: Long? = null,
    val estimatedDeliveryTime: Long? = null,
    val actualDeliveryTime: Long? = null,
    val tripId: String? = null,
    
    // Additional fields to match ViewModel expectations
    val type: String = shipmentType,
    val weightKg: Double = weight
)
