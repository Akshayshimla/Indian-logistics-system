package com.inls.data.local.preferences

import android.content.SharedPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import androidx.core.content.edit

/**
 * Manager for user preferences stored in SharedPreferences
 * Handles temporary state storage before user login and synchronization with Room database
 */
@Singleton
class UserPreferencesManager @Inject constructor(
    private val sharedPreferences: SharedPreferences
) {
    companion object {
        // Current SharedPreferences keys
        private const val PREF_IS_LANGUAGE_SELECTED = "is_language_selected"
        private const val PREF_IS_ONBOARDED = "is_onboarded"
        private const val PREF_IS_BIOMETRIC_ENABLED = "is_biometric_enabled"
        private const val PREF_SELECTED_LANGUAGE = "selected_language"

        // Legacy SharedPreferences keys (to be removed)
        private const val LEGACY_BIOMETRIC_ENABLED = "biometric_enabled"
        private const val LEGACY_LANGUAGE_PREFERENCE = "language_preference"
    }

    init {
        // Clean up legacy preferences
        cleanUpLegacyPreferences()

        // Log current preferences for debugging
        Timber.d("Initializing UserPreferencesManager with values: isLanguageSelected=${getIsLanguageSelected()}, isOnboarded=${getIsOnboarded()}, isBiometricEnabled=${getIsBiometricEnabled()}, selectedLanguage=${getSelectedLanguage()}")
    }

    // StateFlows to observe preference changes
    private val _isLanguageSelectedFlow = MutableStateFlow(getIsLanguageSelected())
    val isLanguageSelectedFlow: Flow<Boolean> = _isLanguageSelectedFlow.asStateFlow()

    private val _isOnboardedFlow = MutableStateFlow(getIsOnboarded())
    val isOnboardedFlow: Flow<Boolean> = _isOnboardedFlow.asStateFlow()

    private val _isBiometricEnabledFlow = MutableStateFlow(getIsBiometricEnabled())
    val isBiometricEnabledFlow: Flow<Boolean> = _isBiometricEnabledFlow.asStateFlow()

    private val _selectedLanguageFlow = MutableStateFlow(getSelectedLanguage())
    val selectedLanguageFlow: Flow<String> = _selectedLanguageFlow.asStateFlow()

    /**
     * Get language selection status
     */
    fun getIsLanguageSelected(): Boolean {
        return sharedPreferences.getBoolean(PREF_IS_LANGUAGE_SELECTED, false)
    }

    /**
     * Set language selection status
     */
    fun setIsLanguageSelected(isSelected: Boolean) {
        sharedPreferences.edit { putBoolean(PREF_IS_LANGUAGE_SELECTED, isSelected) }
        _isLanguageSelectedFlow.value = isSelected
        Timber.d("Language selection status set to: $isSelected")
    }

    /**
     * Get onboarding status
     */
    fun getIsOnboarded(): Boolean {
        return sharedPreferences.getBoolean(PREF_IS_ONBOARDED, false)
    }

    /**
     * Set onboarding status
     */
    fun setIsOnboarded(isOnboarded: Boolean) {
        sharedPreferences.edit { putBoolean(PREF_IS_ONBOARDED, isOnboarded) }
        _isOnboardedFlow.value = isOnboarded
        Timber.d("Onboarding status set to: $isOnboarded")
    }

    /**
     * Get biometric enabled status
     */
    fun getIsBiometricEnabled(): Boolean {
        return sharedPreferences.getBoolean(PREF_IS_BIOMETRIC_ENABLED, false)
    }

    /**
     * Set biometric enabled status
     */
    fun setIsBiometricEnabled(isEnabled: Boolean) {
        sharedPreferences.edit { putBoolean(PREF_IS_BIOMETRIC_ENABLED, isEnabled) }
        _isBiometricEnabledFlow.value = isEnabled
        Timber.d("Biometric enabled status set to: $isEnabled")
    }

    /**
     * Get selected language
     */
    fun getSelectedLanguage(): String {
        return sharedPreferences.getString(PREF_SELECTED_LANGUAGE, "en") ?: "en"
    }

    /**
     * Set selected language
     */
    fun setSelectedLanguage(language: String) {
        sharedPreferences.edit { putString(PREF_SELECTED_LANGUAGE, language) }
        _selectedLanguageFlow.value = language
        Timber.d("Selected language set to: $language")
    }

    /**
     * Clean up legacy SharedPreferences keys that are no longer used
     */
    private fun cleanUpLegacyPreferences() {
        sharedPreferences.edit().apply {
            // Remove legacy keys if they exist
            remove(LEGACY_BIOMETRIC_ENABLED)
            remove(LEGACY_LANGUAGE_PREFERENCE)
            apply()
        }
        Timber.d("Cleaned up legacy SharedPreferences keys")
    }

    /**
     * Clear all temporary user preferences after successful login and sync
     */
    fun clearTemporaryPreferences() {
        sharedPreferences.edit().apply {
            // We don't clear the selected language as it's a persistent preference
            remove(PREF_IS_LANGUAGE_SELECTED)
            remove(PREF_IS_ONBOARDED)
            remove(PREF_IS_BIOMETRIC_ENABLED)
            apply()
        }

        // Reset StateFlows
        _isLanguageSelectedFlow.value = false
        _isOnboardedFlow.value = false
        _isBiometricEnabledFlow.value = false

        Timber.d("Temporary preferences cleared after successful login sync")
    }
}