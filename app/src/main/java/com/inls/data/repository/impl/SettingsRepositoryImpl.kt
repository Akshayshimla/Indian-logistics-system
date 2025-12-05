package com.inls.data.repository.impl

import com.inls.data.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of SettingsRepository
 */
@Singleton
class SettingsRepositoryImpl @Inject constructor() : SettingsRepository {
    
    private val languageFlow = MutableStateFlow("en")
    private var notificationsEnabled = true
    private var darkModeEnabled = false
    private var locationPermissionEnabled = true
    
    override suspend fun getLanguage(): String {
        return languageFlow.value
    }
    
    override suspend fun setLanguage(language: String) {
        languageFlow.value = language
    }
    
    override fun getLanguageFlow(): Flow<String> {
        return languageFlow
    }
    
    override suspend fun getNotificationsEnabled(): Boolean {
        return notificationsEnabled
    }
    
    override suspend fun setNotificationsEnabled(enabled: Boolean) {
        notificationsEnabled = enabled
    }
    
    override suspend fun getDarkModeEnabled(): Boolean {
        return darkModeEnabled
    }
    
    override suspend fun setDarkModeEnabled(enabled: Boolean) {
        darkModeEnabled = enabled
    }
    
    override suspend fun getLocationPermissionEnabled(): Boolean {
        return locationPermissionEnabled
    }
    
    override suspend fun setLocationPermissionEnabled(enabled: Boolean) {
        locationPermissionEnabled = enabled
    }
    
    override suspend fun clearSettings() {
        languageFlow.value = "en"
        notificationsEnabled = true
        darkModeEnabled = false
        locationPermissionEnabled = true
    }
}
