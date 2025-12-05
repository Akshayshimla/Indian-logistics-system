package com.inls.data.local.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity representing disputes raised in the INLS system.
 * Managed by Super Admins.
 */
@Entity(
    tableName = "inls_disputes",
    indices = [
        Index(value = ["disputeId"], unique = true)
    ]
)
data class DisputeEntity(
    @PrimaryKey val disputeId: String,
    val tripId: String?,
    val unionId: String?,
    val raisedBy: String, // userId of the person who raised the dispute
    val raisedByRole: String, // role of the person who raised the dispute
    val assignedTo: String?, // userId of the person assigned to resolve the dispute
    val title: String,
    val description: String,
    val status: String, // "open", "in_progress", "resolved", "closed"
    val priority: String, // "low", "medium", "high", "critical"
    val resolution: String?,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val resolvedAt: Long? = null
)
