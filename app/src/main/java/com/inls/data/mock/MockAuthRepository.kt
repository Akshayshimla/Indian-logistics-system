package com.inls.data.mock

import com.inls.data.model.User
import com.inls.data.model.UserRole
import com.inls.data.repository.AuthRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Mock implementation of AuthRepository for development and testing
 */
@Singleton
class MockAuthRepository @Inject constructor() : AuthRepository {
    
    // In-memory storage for mock users (in a real app, this would be a database)
    private val users = mutableListOf(
        User(
            id = "customer1",
            email = "customer@example.com",
            name = "John Customer",
            phone = "+919876543210",
            role = UserRole.CUSTOMER,
            profilePictureUrl = null,
            isVerified = true,
            preferredLanguage = "en"
        ),
        User(
            id = "driver1",
            email = "driver@example.com",
            name = "Raj Driver",
            phone = "+918765432109",
            role = UserRole.DRIVER,
            profilePictureUrl = null,
            isVerified = true,
            preferredLanguage = "hi"
        ),
        User(
            id = "admin1",
            email = "admin@example.com",
            name = "Priya Admin",
            phone = "+917654321098",
            role = UserRole.UNION_ADMIN,
            profilePictureUrl = null,
            isVerified = true,
            preferredLanguage = "en"
        ),
        User(
            id = "superadmin1",
            email = "superadmin@example.com",
            name = "Vikram Super Admin",
            phone = "+916543210987",
            role = UserRole.SUPER_ADMIN,
            profilePictureUrl = null,
            isVerified = true,
            preferredLanguage = "en"
        )
    )
    
    // Current user state
    private val _currentUser = MutableStateFlow<User?>(null)
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    // User preferences
    private val _biometricEnabled = MutableStateFlow(false)
    private val _currentLanguage = MutableStateFlow("en")
    val currentLanguage: StateFlow<String> = _currentLanguage.asStateFlow()
    private val mockVerificationId = "mock_verification_id_12345"

    /**
     * Mock implementation of phone number verification with OTP code
     * In a real implementation, this would verify the code with the auth provider
     * For testing, we'll just return a mock user if the code matches our mock pattern
     */
    override suspend fun verifyPhoneNumberWithCode(verificationId: String, code: String): Result<User> {
        // Simulate network delay
        delay(1000)
        
        // In a real app, you would verify the code with the auth provider
        // For testing, we'll just check if the code matches our mock pattern
        if (code == "123456") {
            // Find a user with the phone number from the verification ID
            // This is a simplified example - in a real app, you'd get the phone number from the auth provider
            val phoneNumber = verificationId.removePrefix("mock_verification_id_").trim()
            val user = users.find {
                it.phone.replace("\\s", "") == phoneNumber.replace("\\s", "") }
            
            return if (user != null) {
                _currentUser.value = user
                Result.success(user)
            } else {
                // If no user found with this phone number, create a new one for testing
                val newUser = User(
                    id = "user_${System.currentTimeMillis()}",
                    email = "$phoneNumber@example.com",
                    name = "User $phoneNumber",
                    phone = phoneNumber,
                    role = UserRole.CUSTOMER,
                    profilePictureUrl = null,
                    isVerified = true,
                    preferredLanguage = "en" // Default to English
                )
                _currentUser.value = newUser
                Result.success(newUser)
            }
        } else {
            return Result.failure(Exception("Invalid verification code"))
        }
    }
    
    override suspend fun login(email: String, password: String): Result<User> {
        // Simulate network delay
        delay(1000)
        
        // Find user by email and password (in a real app, password would be hashed)
        val user = users.find { it.email.equals(email, ignoreCase = true) }
        
        return if (user != null) {
            _currentUser.value = user
            Result.success(user)
        } else {
            Result.failure(Exception("Invalid email or password"))
        }
    }
    
    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        // Simulate network delay
        delay(1000)
        
        // Check if user exists
        val userExists = users.any { it.email.equals(email, ignoreCase = true) }
        
        return if (userExists) {
            // In a real app, this would send an actual email
            Result.success(Unit)
        } else {
            Result.failure(Exception("User not found"))
        }
    }
    
    override fun getCurrentUser(): Flow<User?> {
        return _currentUser.asStateFlow()
    }
    
    override suspend fun register(email: String, password: String, name: String, phoneNumber: String): Result<User> {
        // Simulate network delay
        delay(1000)
        
        // Check if email already exists
        if (users.any { it.email.equals(email, ignoreCase = true) }) {
            return Result.failure(Exception("Email already registered"))
        }
        
        // Create new user
        val newUser = User(
            id = UUID.randomUUID().toString(),
            email = email,
            name = name,
            phone = phoneNumber,
            role = UserRole.CUSTOMER, // Default role for new users
            profilePictureUrl = null,
            isVerified = false,
            preferredLanguage = "en"
        )
        
        // Add to mock storage
        users.add(newUser)
        
        // Update current user and login state
        _currentUser.value = newUser
        _isLoggedIn.value = true
        
        return Result.success(newUser)
    }

    override suspend fun updateLanguageSelectionStatus(
        userId: String,
        isSelected: Boolean
    ): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun updateOnboardingStatus(
        userId: String,
        isOnboarded: Boolean
    ): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun isLanguageSelected(userId: String): Boolean {
        TODO("Not yet implemented")
    }

    override suspend fun isOnboarded(userId: String): Boolean {
        TODO("Not yet implemented")
    }

    override suspend fun isLoggedIn(userId: String): Boolean {
        TODO("Not yet implemented")
    }

    override suspend fun updateLoginStatus(userId: String, isLoggedIn: Boolean): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun updateBiometricEnabledStatus(
        userId: String,
        isBiometricEnabled: Boolean
    ): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun logout() {
        // Simulate network delay
        delay(500)
        
        // Clear current user and update login state
        _currentUser.value = null
        _isLoggedIn.value = false
    }
    
    override suspend fun updateLanguagePreference(languageCode: String): Result<Unit> {
        // Simulate network delay
        delay(500)
        
        // Update the current language state
        _currentLanguage.value = languageCode
        
        // Update the current user's language preference
        _currentUser.value?.let { user ->
            _currentUser.value = user.copy(preferredLanguage = languageCode)
        }
        
        return Result.success(Unit)
    }
    
    override suspend fun updateBiometricSetting(enabled: Boolean): Result<Unit> {
        // Mock implementation - just return success
        _biometricEnabled.value = enabled
        return Result.success(Unit)
    }

    /**
     * Get the currently selected language
     * @return ISO language code of the selected language (e.g., "en", "hi")
     */
    override suspend fun getSelectedLanguage(): String {
        return _currentUser.value?.preferredLanguage ?: "en"
    }

    override suspend fun authenticateWithBiometrics(): Result<User> {
        // Simulate biometric authentication delay
        delay(1000)
        
        // For mock purposes, we'll just return the current user if logged in and biometrics are enabled
        return if (_biometricEnabled.value) {
            val currentUser = _currentUser.value
            if (currentUser != null) {
                Result.success(currentUser)
            } else {
                Result.failure(Exception("No user is currently logged in"))
            }
        } else {
            Result.failure(Exception("Biometric authentication is not enabled"))
        }
    }
    
    override suspend fun isBiometricEnabled(): Boolean {
        return _biometricEnabled.value
    }

    /**
     * Mock implementation of phone number verification
     * In a real implementation, this would send an SMS with a verification code
     * For testing, we'll just return a mock verification ID
     */
    override suspend fun startPhoneNumberVerification(phoneNumber: String): Result<String> {
        // Simulate network delay
        delay(1000)
        
        // In a real app, you would validate the phone number format here
        if (phoneNumber.isBlank()) {
            return Result.failure(IllegalArgumentException("Phone number cannot be empty"))
        }
        
        // For testing purposes, we'll just return a mock verification ID
        // In a real implementation, this would be provided by the phone auth provider
        return Result.success("$mockVerificationId$phoneNumber")
    }
}
