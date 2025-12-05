package com.inls.data.local.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity representing truck unions registered in the INLS system.
 * Managed by Super Admins.
 */
@Entity(
    tableName = "inls_unions",
    indices = [
        Index(value = ["unionId"], unique = true),
        Index(value = ["contactNumber"], unique = true),
        Index(value = ["email"], unique = true),
        Index(value = ["registrationId"], unique = true)
    ]
)
data class UnionEntity(
    @PrimaryKey val unionId: String,
    val name: String,
    val adminName: String,
    val contactNumber: String,
    val email: String,
    val registrationId: String,
    val region: String,
    val address: String,
    val city: String,
    val state: String,
    val description: String? = null,
    val logoUrl: String? = null,
    val status: String, // "pending", "approved", "suspended"
    val memberCount: Int = 0,
    val activeTrips: Int = 0,
    val totalRevenue: Double = 0.0,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val lastActive: Long? = null
)
