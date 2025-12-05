package com.inls.ui.screens.driver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inls.data.repository.SettingsRepository
import com.inls.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI State for the Driver Settings Screen
 */
data class DriverSettingsUiState(
    val isLoading: Boolean = true,
    val language: String = "en",
    val notificationsEnabled: Boolean = true,
    val darkModeEnabled: Boolean = false,
    val locationPermissionEnabled: Boolean = true,
    val error: String? = null
)

/**
 * ViewModel for the Driver Settings Screen
 */
@HiltViewModel
class DriverSettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(DriverSettingsUiState())
    val uiState: StateFlow<DriverSettingsUiState> = _uiState.asStateFlow()
    
    init {
        loadSettings()
    }
    
    private fun loadSettings() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                
                // Get current user off the main thread
                val currentUser = userRepository.getCurrentUser()
                
                if (currentUser != null) {
                    // Load settings in parallel using coroutines
                    val languageDeferred = async { settingsRepository.getLanguage() }
                    val notificationsDeferred = async { settingsRepository.getNotificationsEnabled() }
                    val darkModeDeferred = async { settingsRepository.getDarkModeEnabled() }
                    val locationDeferred = async { settingsRepository.getLocationPermissionEnabled() }
                    
                    // Await all settings
                    val results = awaitAll(
                        languageDeferred, 
                        notificationsDeferred, 
                        darkModeDeferred, 
                        locationDeferred
                    )
                    
                    val language = results[0] as String
                    val notificationsEnabled = results[1] as Boolean
                    val darkModeEnabled = results[2] as Boolean
                    val locationPermissionEnabled = results[3] as Boolean
                    
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            language = language,
                            notificationsEnabled = notificationsEnabled,
                            darkModeEnabled = darkModeEnabled,
                            locationPermissionEnabled = locationPermissionEnabled,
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
                        error = "Error loading settings: ${e.message}"
                    )
                }
            }
        }
    }
    
    /**
     * Update language setting
     */
    fun updateLanguage(language: String) {
        viewModelScope.launch {
            try {
                settingsRepository.setLanguage(language)
                
                _uiState.update { 
                    it.copy(language = language)
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        error = "Error updating language: ${e.message}"
                    )
                }
            }
        }
    }
    
    /**
     * Update notification settings
     */
    fun updateNotificationSettings(enabled: Boolean) {
        viewModelScope.launch {
            try {
                settingsRepository.setNotificationsEnabled(enabled)
                
                _uiState.update { 
                    it.copy(notificationsEnabled = enabled)
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        error = "Error updating notification settings: ${e.message}"
                    )
                }
            }
        }
    }
    
    /**
     * Update dark mode settings
     */
    fun updateDarkModeSettings(enabled: Boolean) {
        viewModelScope.launch {
            try {
                settingsRepository.setDarkModeEnabled(enabled)
                
                _uiState.update { 
                    it.copy(darkModeEnabled = enabled)
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        error = "Error updating dark mode settings: ${e.message}"
                    )
                }
            }
        }
    }
    
    /**
     * Update location permission settings
     */
    fun updateLocationPermissionSettings(enabled: Boolean) {
        viewModelScope.launch {
            try {
                settingsRepository.setLocationPermissionEnabled(enabled)
                
                _uiState.update { 
                    it.copy(locationPermissionEnabled = enabled)
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        error = "Error updating location permission settings: ${e.message}"
                    )
                }
            }
        }
    }
    
    /**
     * Logout user
     */
    fun logout() {
        viewModelScope.launch {
            try {
                userRepository.logout()
                
                // In a real app, we would also:
                // 1. Clear any user-specific data
                // 2. Navigate to login screen
                // 3. Show logout confirmation
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        error = "Error logging out: ${e.message}"
                    )
                }
            }
        }
    }
}
