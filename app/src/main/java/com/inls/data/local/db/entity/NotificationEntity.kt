package com.inls.data.local.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Stores all notifications sent to a user (via FCM or in-app), supports local persistence & read tracking.
 */
@Entity(
    tableName = "inls_notifications",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class, 
            parentColumns = ["userId"], 
            childColumns = ["userId"], 
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("userId"),
        Index(value = ["notificationId"], unique = true)
    ]
)
data class NotificationEntity(
    @PrimaryKey val notificationId: String,
    val userId: String,
    val title: String,
    val body: String,
    val type: String, // trip_update, kyc_status, payment, system_alert
    val isRead: Boolean = false,
    val receivedAt: Long = System.currentTimeMillis(),
    val tripId: String? = null // Optional reference to a trip
)
