package com.inls.data.repository

import android.content.SharedPreferences
import com.inls.data.local.db.entity.LoginSessionEntity
import com.inls.data.local.db.entity.UserEntity
import com.inls.data.local.preferences.UserPreferencesManager
import com.inls.data.model.User
import com.inls.data.model.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import androidx.core.content.edit
import timber.log.Timber

/**
 * Implementation of AuthRepository using Room database for local authentication
 * This is used for mock data and offline authentication
 */
@Singleton
class LocalAuthRepository @Inject constructor(
    private val userRepository: UserRepository,
    private val sharedPreferences: SharedPreferences,
    private val userPreferencesManager: UserPreferencesManager
) : AuthRepository {

    companion object {
        private const val PREF_CURRENT_USER_ID = "current_user_id"
    }

    // Current user state
    private val currentUserFlow = MutableStateFlow<User?>(null)
    
    init {
        // Check if there's a saved user session
        val savedUserId = sharedPreferences.getString(PREF_CURRENT_USER_ID, null)
        if (savedUserId != null) {
            // Load user from database if there's a saved session
            // Using GlobalScope for initialization - in a real app, consider using a more appropriate scope
            // such as viewModelScope or lifecycleScope from an Activity/Fragment
            @Suppress("OPT_IN_USAGE")
            kotlinx.coroutines.GlobalScope.launch {
                loadSavedUser(savedUserId)
            }
        }
    }
    
    private suspend fun loadSavedUser(userId: String) {
        try {
            val userEntity = userRepository.getUserById(userId)
            if (userEntity != null) {
                currentUserFlow.value = mapUserEntityToUser(userEntity)
            }
        } catch (_: Exception) {
            // Failed to load user, clear the saved session
            sharedPreferences.edit { remove(PREF_CURRENT_USER_ID) }
        }
    }

    /**
     * Login with email and password
     */
    override suspend fun login(email: String, password: String): Result<User> {
        return try {
            val userEntity = userRepository.loginWithEmail(email, password)
                ?: return Result.failure(Exception("Invalid email or password"))

            // Create a new session
            val sessionId = UUID.randomUUID().toString()
            val session = LoginSessionEntity(
                sessionId = sessionId,
                userId = userEntity.userId,
                authToken = "mock-token-${userEntity.userId}",
                refreshToken = "mock-refresh-token-${userEntity.userId}"
            )

            // Save session
            userRepository.saveSession(session)

            // Save current user ID to preferences
            sharedPreferences.edit { putString(PREF_CURRENT_USER_ID, userEntity.userId) }

            syncPreferencesToDatabase(userEntity.userId)

            // Update login status in Room database (not in SharedPreferences)
            userRepository.updateLoginStatus(userEntity.userId, true)
            
            // Get the latest state from SharedPreferences
            val isLanguageSelected = userPreferencesManager.getIsLanguageSelected()
            val isOnboarded = userPreferencesManager.getIsOnboarded()
            
            // Update the user's state in the database using DAO methods
            if (isLanguageSelected) {
                userRepository.updateLanguageSelected(userEntity.userId, true)
            }
            if (isOnboarded) {
                userRepository.updateOnboardingStatus(userEntity.userId, true)
            }
            
            // Get the fully updated user from the database
            val updatedUser = userRepository.getUserById(userEntity.userId) ?: userEntity
            
            // Update current user flow with the fully updated user
            val user = mapUserEntityToUser(updatedUser)
            currentUserFlow.value = user
            
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Send password reset email
     */
    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> = try {
        // Mock implementation - just check if user exists
        val user = userRepository.getUserByEmail(email)
        if (user != null) {
            Result.success(Unit)
        } else {
            Result.failure(Exception("User not found"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    /**
     * Get the current logged-in user
     */
    override fun getCurrentUser(): Flow<User?> = currentUserFlow
    
    /**
     * Logout the current user
     */
    override suspend fun logout() {
        val currentUserId = currentUserFlow.value?.id
        if (currentUserId != null) {
            // Clear session
            userRepository.clearSession(currentUserId)
        }
        
        // Clear saved user ID
        sharedPreferences.edit { remove(PREF_CURRENT_USER_ID) }
        
        // Clear current user
        currentUserFlow.value = null
    }
    
    /**
     * Update user's preferred language
     */
    override suspend fun updateLanguagePreference(languageCode: String): Result<Unit> = try {
        userPreferencesManager.setSelectedLanguage(languageCode)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Update language selection status for the user
     */
    override suspend fun updateLanguageSelectionStatus(
        userId: String,
        isSelected: Boolean
    ): Result<Unit> = try {
        // Update in Room database if user is logged in
        userRepository.updateLanguageSelected(userId, isSelected)
        
        // Also update in SharedPreferences for temporary storage
        userPreferencesManager.setIsLanguageSelected(isSelected)
        
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Update biometric authentication setting
     */
    override suspend fun updateBiometricSetting(enabled: Boolean): Result<Unit> = try {

        // Update biometric enabled flag for current user
        val userId = currentUserFlow.value?.id
        if (userId != null) {
            userRepository.updateBiometricStatus(userId, enabled)
        }

        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Start phone number verification
     * Mock implementation - always succeeds with a fake verification ID
     */
    override suspend fun startPhoneNumberVerification(phoneNumber: String): Result<String> = try {
        // Check if user exists with this phone number
        val user = userRepository.getUserByPhone(phoneNumber)
        if (user != null) {
            Result.success("mock-verification-id-${phoneNumber.hashCode()}")
        } else {
            Result.failure(Exception("Phone number not registered"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    /**
     * Verify phone number with code
     * Mock implementation - accepts any 6-digit code
     */
    override suspend fun verifyPhoneNumberWithCode(verificationId: String, code: String): Result<User> {
        return try {
            if (code.length != 6 || !code.all { it.isDigit() }) {
                return Result.failure(Exception("Invalid verification code"))
            }

            // Extract phone number from verification ID
            val phoneHash = verificationId.substringAfterLast('-').toIntOrNull()
                ?: return Result.failure(Exception("Invalid verification ID"))

            // Find user by phone hash
            val users = userRepository.getUsersByRole("customer")
            val user = users.find { it.phoneNumber.hashCode() == phoneHash }
                ?: return Result.failure(Exception("User not found"))

            // Create a new session
            val sessionId = UUID.randomUUID().toString()
            val session = LoginSessionEntity(
                sessionId = sessionId,
                userId = user.userId,
                authToken = "mock-token-${user.userId}",
                refreshToken = "mock-refresh-token-${user.userId}"
            )

            // Save session
            userRepository.saveSession(session)

            // Save current user ID to preferences
            sharedPreferences.edit { putString(PREF_CURRENT_USER_ID, user.userId) }

            // Update current user flow
            val mappedUser = mapUserEntityToUser(user)
            currentUserFlow.value = mappedUser

            Result.success(mappedUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Authenticate user using biometric authentication
     * @return Result containing User if successful, or Exception if failed
     */
    override suspend fun authenticateWithBiometrics(): Result<User> {
        return try {
            val userId = sharedPreferences.getString(PREF_CURRENT_USER_ID, null)
                ?: return Result.failure(Exception("No saved user for biometric authentication"))

            val userEntity = userRepository.getUserById(userId)
                ?: return Result.failure(Exception("User not found"))

            // Create a new session
            val sessionId = UUID.randomUUID().toString()
            val session = LoginSessionEntity(
                sessionId = sessionId,
                userId = userEntity.userId,
                authToken = "mock-token-${userEntity.userId}",
                refreshToken = "mock-refresh-token-${userEntity.userId}"
            )

            // Save session
            userRepository.saveSession(session)

            // Update current user flow
            val user = mapUserEntityToUser(userEntity)
            currentUserFlow.value = user

            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Register a new user
     * Not implemented for mock data
     */
    override suspend fun register(
        email: String, 
        password: String, 
        name: String, 
        phoneNumber: String
    ): Result<User> = Result.failure(Exception("Registration not implemented in mock mode"))
    
    /**
     * Update onboarding status for the user
     */
    override suspend fun updateOnboardingStatus(
        userId: String,
        isOnboarded: Boolean
    ): Result<Unit> = try {
        // Update in Room database if user is logged in
        userRepository.updateOnboardingStatus(userId, isOnboarded)
        
        // Also update in SharedPreferences for temporary storage
        userPreferencesManager.setIsOnboarded(isOnboarded)
        
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Check if language has been selected
     */
    override suspend fun isLanguageSelected(userId: String): Boolean {
        // First check Room database if user is logged in
        val user = userRepository.getUserById(userId)
        if (user != null) {
            return user.isLanguageSelected
        }
        
        // Fall back to SharedPreferences for temporary storage
        return userPreferencesManager.getIsLanguageSelected()
    }

    /**
     * Check if onboarding has been completed
     */
    override suspend fun isOnboarded(userId: String): Boolean {
        // First check Room database if user is logged in
        val user = userRepository.getUserById(userId)
        if (user != null) {
            return user.isOnboarded
        }
        
        // Fall back to SharedPreferences for temporary storage
        return userPreferencesManager.getIsOnboarded()
    }

    /**
     * Check if user is logged in
     */
    override suspend fun isLoggedIn(userId: String): Boolean {
        // Only check Room database for login status, not SharedPreferences
        return userRepository.isLoggedIn(userId)
    }

    /**
     * Update login status for the user
     */
    override suspend fun updateLoginStatus(
        userId: String,
        isLoggedIn: Boolean
    ): Result<Unit> = try {
        // Only update login status in Room database, not in SharedPreferences
        userRepository.updateLoginStatus(userId, isLoggedIn)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    /**
     * Update biometric enabled status for the user
     */
    override suspend fun updateBiometricEnabledStatus(
        userId: String,
        isBiometricEnabled: Boolean
    ): Result<Unit> = try {
        userRepository.updateBiometricStatus(userId, isBiometricEnabled)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    /**
     * Get the currently selected language
     */
    override suspend fun getSelectedLanguage(): String {
        return userPreferencesManager.getSelectedLanguage()
    }
    
    override suspend fun isBiometricEnabled(): Boolean {
        // Return the biometric enabled status from preferences
        return userPreferencesManager.getIsBiometricEnabled()
    }
    
    /**
     * Sync temporary preferences from SharedPreferences to Room database
     * and clear temporary preferences after successful sync
     */
    private suspend fun syncPreferencesToDatabase(userId: String) {
        try {
            // Get temporary preferences
            val isLanguageSelected = userPreferencesManager.getIsLanguageSelected()
            val isOnboarded = userPreferencesManager.getIsOnboarded()
            val selectedLanguage = userPreferencesManager.getSelectedLanguage()
            
            // Update Room database with temporary preferences
            userRepository.updateLanguageSelected(userId, isLanguageSelected)
            userRepository.updateOnboardingStatus(userId, isOnboarded)

            // Update language preference if selected
            if (isLanguageSelected) {
                sharedPreferences.edit { putString("language", selectedLanguage) }
            }
            
            // Clear temporary preferences after successful sync
            userPreferencesManager.clearTemporaryPreferences()
        } catch (e: Exception) {
            // Log error but don't fail the login process
            Timber.e(e, "Failed to sync preferences to database")
        }
    }

    /**
     * Map UserEntity to User model
     */
    private fun mapUserEntityToUser(entity: UserEntity): User {
        val role = when(entity.role) {
            "customer" -> UserRole.CUSTOMER
            "driver" -> UserRole.DRIVER
            "admin" -> UserRole.UNION_ADMIN
            "super_admin" -> UserRole.SUPER_ADMIN
            else -> UserRole.CUSTOMER
        }
        
        return User(
            id = entity.userId,
            name = entity.name,
            email = entity.email ?: "",
            phone = entity.phoneNumber,
            role = role,
            profilePictureUrl = null,
            isVerified = entity.isActive,
            preferredLanguage = "en"
        )
    }
    
    /**
     * Get users by role (helper method)
     */
    private suspend fun getUsersByRole(role: String): List<UserEntity> {
        return userRepository.getUsersByRole(role)
    }
}