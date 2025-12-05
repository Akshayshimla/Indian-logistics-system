package com.inls.data.repository

import com.inls.data.model.Notification
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for notification-related operations
 */
interface NotificationRepository {
    
    /**
     * Get all notifications for a specific user
     * @param userId The ID of the user
     * @return List of notifications for the user
     */
    suspend fun getNotificationsForUser(userId: String): List<Notification>
    
    /**
     * Get notification by ID
     * @param notificationId The ID of the notification
     * @return The notification or null if not found
     */
    suspend fun getNotificationById(notificationId: String): Notification?
    
    /**
     * Mark a notification as read
     * @param notificationId The ID of the notification to mark as read
     */
    suspend fun markNotificationAsRead(notificationId: String)
    
    /**
     * Mark all notifications as read for a specific user
     * @param userId The ID of the user
     */
    suspend fun markAllNotificationsAsRead(userId: String)
    
    /**
     * Create a new notification
     * @param notification The notification to create
     */
    suspend fun createNotification(notification: Notification)
    
    /**
     * Delete a notification
     * @param notificationId The ID of the notification to delete
     */
    suspend fun deleteNotification(notificationId: String)
    
    /**
     * Get unread notification count for a specific user
     * @param userId The ID of the user
     * @return The count of unread notifications
     */
    suspend fun getUnreadNotificationCount(userId: String): Int
    
    /**
     * Get unread notification count as a Flow for a specific user
     * @param userId The ID of the user
     * @return Flow of unread notification count
     */
    fun getUnreadNotificationCountFlow(userId: String): Flow<Int>
}
