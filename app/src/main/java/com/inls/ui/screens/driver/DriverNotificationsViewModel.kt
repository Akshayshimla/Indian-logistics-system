package com.inls.ui.screens.driver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inls.data.repository.NotificationRepository
import com.inls.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

/**
 * Data class representing a notification in the UI
 */
data class NotificationUiModel(
    val id: String,
    val title: String,
    val message: String,
    val time: String,
    val type: String,
    val isRead: Boolean,
    val tripId: String? = null
)

/**
 * UI State for the Driver Notifications Screen
 */
data class DriverNotificationsUiState(
    val isLoading: Boolean = true,
    val notifications: List<NotificationUiModel> = emptyList(),
    val error: String? = null
)

/**
 * ViewModel for the Driver Notifications Screen
 */
@HiltViewModel
class DriverNotificationsViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(DriverNotificationsUiState())
    val uiState: StateFlow<DriverNotificationsUiState> = _uiState.asStateFlow()
    
    init {
        loadNotifications()
    }
    
    private fun loadNotifications() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                
                // Get current user off the main thread
                val currentUser = userRepository.getCurrentUser()
                
                if (currentUser != null) {
                    // Get notifications in a coroutine
                    val notifications = notificationRepository.getNotificationsForUser(currentUser.userId)
                    
                    // Process notifications on a background thread
                    val processedNotifications = withContext(Dispatchers.Default) {
                        val dateFormat = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
                        
                        // Create a map of notification IDs to timestamps for faster lookups
                        val notificationMap = notifications.associate { it.notificationId to it.timestamp }
                        
                        // Map to UI models
                        notifications.map { notification ->
                            NotificationUiModel(
                                id = notification.notificationId,
                                title = notification.title,
                                message = notification.message,
                                time = dateFormat.format(Date(notification.timestamp)),
                                type = notification.type,
                                isRead = notification.isRead,
                                tripId = notification.tripId
                            )
                        }.sortedWith(compareByDescending<NotificationUiModel> { 
                            if (it.isRead) 0 else 1 
                        }.thenByDescending { notification ->
                            notificationMap[notification.id] ?: 0L
                        })
                    }
                    
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            notifications = processedNotifications,
                            error = null
                        )
                    }
                } else {
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            error = "No user found"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        error = "Error loading notifications: ${e.message}"
                    )
                }
            }
        }
    }
    
    /**
     * Mark a notification as read
     */
    fun markAsRead(notificationId: String) {
        viewModelScope.launch {
            try {
                // Update notification in repository
                notificationRepository.markNotificationAsRead(notificationId)
                
                // Update UI state
                _uiState.update { state ->
                    val updatedNotifications = state.notifications.map { notification ->
                        if (notification.id == notificationId) {
                            notification.copy(isRead = true)
                        } else {
                            notification
                        }
                    }
                    
                    state.copy(notifications = updatedNotifications)
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        error = "Error marking notification as read: ${e.message}"
                    )
                }
            }
        }
    }
    
    /**
     * Mark all notifications as read
     */
    fun markAllAsRead() {
        viewModelScope.launch {
            try {
                val currentUser = userRepository.getCurrentUser()
                
                if (currentUser != null) {
                    // Mark all notifications as read in repository
                    notificationRepository.markAllNotificationsAsRead(currentUser.userId)
                    
                    // Update UI state
                    _uiState.update { state ->
                        val updatedNotifications = state.notifications.map { notification ->
                            notification.copy(isRead = true)
                        }
                        
                        state.copy(notifications = updatedNotifications)
                    }
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        error = "Error marking all notifications as read: ${e.message}"
                    )
                }
            }
        }
    }
    
    /**
     * Refresh notifications
     */
    fun refreshNotifications() {
        loadNotifications()
    }
}
