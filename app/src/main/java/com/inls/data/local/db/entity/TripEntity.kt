package com.inls.data.local.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity representing logistics trips in the INLS system.
 */
@Entity(
    tableName = "inls_trips",
    indices = [
        Index(value = ["tripId"], unique = true),
        Index(value = ["shipmentId"], unique = true)
    ]
)
data class TripEntity(
    @PrimaryKey val tripId: String,
    val unionId: String,
    val driverId: String,
    val customerId: String,
    val shipmentId: String,
    val status: String, // "pending", "in_progress", "completed", "cancelled"
    val startLocation: String,
    val endLocation: String,
    val startTime: Long?,
    val endTime: Long?,
    val distance: Double, // in kilometers
    val fare: Double,
    val rating: Float? = null,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)