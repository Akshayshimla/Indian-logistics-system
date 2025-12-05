package com.inls.data.repository

import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for app settings-related operations
 */
interface SettingsRepository {
    
    /**
     * Get the current language setting
     * @return The language code (e.g., "en", "hi")
     */
    suspend fun getLanguage(): String
    
    /**
     * Set the language setting
     * @param language The language code to set
     */
    suspend fun setLanguage(language: String)
    
    /**
     * Get the language as a Flow
     * @return Flow of the current language code
     */
    fun getLanguageFlow(): Flow<String>
    
    /**
     * Get notification settings
     * @return True if notifications are enabled, false otherwise
     */
    suspend fun getNotificationsEnabled(): Boolean
    
    /**
     * Set notification settings
     * @param enabled True to enable notifications, false to disable
     */
    suspend fun setNotificationsEnabled(enabled: Boolean)
    
    /**
     * Get dark mode settings
     * @return True if dark mode is enabled, false otherwise
     */
    suspend fun getDarkModeEnabled(): Boolean
    
    /**
     * Set dark mode settings
     * @param enabled True to enable dark mode, false to disable
     */
    suspend fun setDarkModeEnabled(enabled: Boolean)
    
    /**
     * Get location permission settings
     * @return True if location permission is enabled, false otherwise
     */
    suspend fun getLocationPermissionEnabled(): Boolean
    
    /**
     * Set location permission settings
     * @param enabled True to enable location permission, false to disable
     */
    suspend fun setLocationPermissionEnabled(enabled: Boolean)
    
    /**
     * Clear all settings (used when logging out)
     */
    suspend fun clearSettings()
}
