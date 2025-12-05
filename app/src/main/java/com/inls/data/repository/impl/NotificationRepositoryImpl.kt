package com.inls.data.repository.impl

import com.inls.data.model.Notification
import com.inls.data.repository.NotificationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of NotificationRepository
 */
@Singleton
class NotificationRepositoryImpl @Inject constructor() : NotificationRepository {
    
    private val notifications = mutableListOf<Notification>()
    private val unreadNotificationCountFlow = MutableStateFlow(0)
    
    init {
        // Initialize with sample data for development
        notifications.add(
            Notification(
                notificationId = "notif_1",
                userId = "driver_1",
                title = "New Trip Assigned",
                message = "You have been assigned a new trip from Delhi to Mumbai",
                type = "TRIP_ASSIGNED",
                isRead = false,
                timestamp = System.currentTimeMillis() - 3600000, // 1 hour ago
                tripId = "trip_1"
            )
        )
        
        notifications.add(
            Notification(
                notificationId = "notif_2",
                userId = "driver_1",
                title = "Payment Received",
                message = "You have received a payment of ₹5,000 for trip #trip_2",
                type = "PAYMENT",
                isRead = true,
                timestamp = System.currentTimeMillis() - 86400000, // 1 day ago
                tripId = "trip_2"
            )
        )
        
        notifications.add(
            Notification(
                notificationId = "notif_3",
                userId = "driver_1",
                title = "KYC Verification",
                message = "Your KYC documents have been verified successfully",
                type = "KYC",
                isRead = false,
                timestamp = System.currentTimeMillis() - 172800000, // 2 days ago
                tripId = null
            )
        )
        
        // Update unread count
        updateUnreadCount("driver_1")
    }
    
    override suspend fun getNotificationsForUser(userId: String): List<Notification> {
        return notifications.filter { it.userId == userId }
    }
    
    override suspend fun getNotificationById(notificationId: String): Notification? {
        return notifications.find { it.notificationId == notificationId }
    }
    
    override suspend fun markNotificationAsRead(notificationId: String) {
        val index = notifications.indexOfFirst { it.notificationId == notificationId }
        if (index != -1) {
            val notification = notifications[index]
            notifications[index] = notification.copy(isRead = true)
            
            // Update unread count for the user
            updateUnreadCount(notification.userId)
        }
    }
    
    override suspend fun markAllNotificationsAsRead(userId: String) {
        notifications.forEachIndexed { index, notification ->
            if (notification.userId == userId && !notification.isRead) {
                notifications[index] = notification.copy(isRead = true)
            }
        }
        
        // Update unread count
        updateUnreadCount(userId)
    }
    
    override suspend fun createNotification(notification: Notification) {
        notifications.add(notification)
        
        // Update unread count
        updateUnreadCount(notification.userId)
    }
    
    override suspend fun deleteNotification(notificationId: String) {
        val notification = notifications.find { it.notificationId == notificationId }
        if (notification != null) {
            notifications.removeIf { it.notificationId == notificationId }
            
            // Update unread count
            updateUnreadCount(notification.userId)
        }
    }
    
    override suspend fun getUnreadNotificationCount(userId: String): Int {
        return notifications.count { it.userId == userId && !it.isRead }
    }
    
    override fun getUnreadNotificationCountFlow(userId: String): Flow<Int> {
        return unreadNotificationCountFlow.map { 
            notifications.count { it.userId == userId && !it.isRead }
        }
    }
    
    private fun updateUnreadCount(userId: String) {
        val count = notifications.count { it.userId == userId && !it.isRead }
        unreadNotificationCountFlow.value = count
    }
}
