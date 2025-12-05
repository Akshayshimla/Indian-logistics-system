package com.inls.data.local.db.dao

import androidx.room.*
import com.inls.data.local.db.entity.NotificationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("SELECT * FROM inls_notifications WHERE userId = :userId ORDER BY receivedAt DESC")
    fun getUserNotifications(userId: String): Flow<List<NotificationEntity>>

    @Query("UPDATE inls_notifications SET isRead = 1 WHERE notificationId = :notificationId")
    suspend fun markAsRead(notificationId: String)
    
    @Query("UPDATE inls_notifications SET isRead = 1 WHERE userId = :userId")
    suspend fun markAllAsRead(userId: String)
    
    @Query("SELECT COUNT(*) FROM inls_notifications WHERE userId = :userId AND isRead = 0")
    suspend fun getUnreadCount(userId: String): Int
}
