package com.inls.data.model

/**
 * Data class representing a notification
 */
data class Notification(
    val notificationId: String,
    val userId: String,
    val title: String,
    val message: String,
    val type: String,
    val isRead: Boolean,
    val timestamp: Long,
    val tripId: String? = null
)
