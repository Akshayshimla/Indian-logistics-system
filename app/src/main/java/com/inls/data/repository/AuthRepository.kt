package com.inls.data.repository

import com.inls.data.model.User
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for authentication operations
 */
interface AuthRepository {
    /**
     * Login with email and password
     * @param email User's email
     * @param password User's password
     * @return Result containing User if successful, or Exception if failed
     */
    suspend fun login(email: String, password: String): Result<User>
    
    /**
     * Send password reset email
     * @param email User's email
     * @return Result indicating success or failure
     */
    suspend fun sendPasswordResetEmail(email: String): Result<Unit>
    
    /**
     * Get the current logged-in user
     * @return Flow of the current user, null if not logged in
     */
    fun getCurrentUser(): Flow<User?>
    
    /**
     * Logout the current user
     */
    suspend fun logout()

    /**
     * Update user's preferred language
     * @param languageCode ISO language code
     * @return Result indicating success or failure
     */
    suspend fun updateLanguagePreference(languageCode: String): Result<Unit>

    /**
     * Update biometric authentication setting
     * @param enabled Whether biometric auth is enabled
     * @return Result indicating success or failure
     */
    suspend fun updateBiometricSetting(enabled: Boolean): Result<Unit>
    
    /**
     * Start phone number verification process
     * @param phoneNumber User's phone number with country code
     * @return Result containing verification ID if successful, or Exception if failed
     */
    suspend fun startPhoneNumberVerification(phoneNumber: String): Result<String>
    
    /**
     * Verify phone number with OTP code
     * @param verificationId ID received from startPhoneNumberVerification
     * @param code OTP code received by the user
     * @return Result containing User if successful, or Exception if failed
     */
    suspend fun verifyPhoneNumberWithCode(verificationId: String, code: String): Result<User>
    
    /**
     * Authenticate user using biometric authentication
     * @return Result containing User if successful, or Exception if failed
     */
    suspend fun authenticateWithBiometrics(): Result<User>
    
    /**
     * Check if biometric authentication is enabled for the current user
     * @return true if biometric authentication is enabled, false otherwise
     */
    suspend fun isBiometricEnabled(): Boolean
    
    /**
     * Register a new user
     * @param email User's email
     * @param password User's password
     * @param name User's full name
     * @param phoneNumber User's phone number
     * @return Result containing the registered User if successful, or Exception if failed
     */
    suspend fun register(
        email: String,
        password: String,
        name: String,
        phoneNumber: String
    ): Result<User>

    /**
     * Update language selection status for the user
     * @param userId User ID
     * @param isSelected Whether language has been selected
     * @return Result indicating success or failure
     */
    suspend fun updateLanguageSelectionStatus(userId: String, isSelected: Boolean): Result<Unit>

    /**
     * Update onboarding status for the user
     * @param userId User ID
     * @param isOnboarded Whether user has completed onboarding
     * @return Result indicating success or failure
     */
    suspend fun updateOnboardingStatus(userId: String, isOnboarded: Boolean): Result<Unit>

    /**
     * Check if user has selected a language
     * @param userId User ID
     * @return true if language has been selected, false otherwise
     */
    suspend fun isLanguageSelected(userId: String): Boolean

    /**
     * Check if user has completed onboarding
     * @param userId User ID
     * @return true if user has completed onboarding, false otherwise
     */
    suspend fun isOnboarded(userId: String): Boolean

    /**
     * Check if user is logged in
     * @param userId User ID
     * @return true if user is logged in, false otherwise
     */
    suspend fun isLoggedIn(userId: String): Boolean

    /**
     * Update login status for the user
     * @param userId User ID
     * @param isLoggedIn Whether user is logged in
     * @return Result indicating success or failure
     */
    suspend fun updateLoginStatus(userId: String, isLoggedIn: Boolean): Result<Unit>

    /**
     * Update biometric enabled status for the user
     * @param userId User ID
     * @param isBiometricEnabled Whether biometric is enabled
     * @return Result indicating success or failure
     */
    suspend fun updateBiometricEnabledStatus(userId: String, isBiometricEnabled: Boolean): Result<Unit>
    
    /**
     * Get the currently selected language
     * @return ISO language code of the selected language
     */
    suspend fun getSelectedLanguage(): String
}
