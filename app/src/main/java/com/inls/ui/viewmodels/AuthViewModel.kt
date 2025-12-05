package com.inls.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inls.data.local.db.entity.LoginSessionEntity
import com.inls.data.local.db.entity.UserEntity
import com.inls.data.local.db.seeder.DemoUserCredential
import com.inls.data.local.preferences.UserPreferencesManager
import com.inls.data.model.UserRole
import com.inls.data.repository.UserRepository
import com.inls.ui.screens.global.ResetPasswordState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.util.UUID
import javax.inject.Inject

/**
 * ViewModel for handling authentication-related operations.
 */
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val userPreferencesManager: UserPreferencesManager
) : ViewModel() {

    // State for login credentials
    private val _loginCredentials = MutableStateFlow<LoginCredentials?>(null)
    val loginCredentials: StateFlow<LoginCredentials?> = _loginCredentials.asStateFlow()

    // State for current user
    val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    // State for biometric enabled
    private val _isBiometricEnabled = MutableStateFlow(false)
    val isBiometricEnabled: StateFlow<Boolean> = _isBiometricEnabled.asStateFlow()
    
    // State for demo users (for dropdown)
    private val _demoUsers = MutableStateFlow<List<DemoUserCredential>>(emptyList())
    val demoUsers: StateFlow<List<DemoUserCredential>> = _demoUsers.asStateFlow()
    
    // State for reset password flow
    private val _resetPasswordState = MutableStateFlow<ResetPasswordState>(ResetPasswordState.Idle)
    val resetPasswordState: StateFlow<ResetPasswordState> = _resetPasswordState.asStateFlow()
    
    // State for language selection
    private val _isLanguageSelected = MutableStateFlow(false)
    val isLanguageSelected = _isLanguageSelected.asStateFlow()
    
    // State for onboarding completion
    private val _isOnboarded = MutableStateFlow(false)
    val isOnboarded = _isOnboarded.asStateFlow()
    
    // State for login status
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn = _isLoggedIn.asStateFlow()
    
    // State for preferred language
    private val _preferredLanguage = MutableStateFlow("en")
    val preferredLanguage = _preferredLanguage.asStateFlow()

    init {
        // Load initial state from SharedPreferences
        _preferredLanguage.value = userPreferencesManager.getSelectedLanguage()
        _isLanguageSelected.value = userPreferencesManager.getIsLanguageSelected()
        _isOnboarded.value = userPreferencesManager.getIsOnboarded()
        _isBiometricEnabled.value = userPreferencesManager.getIsBiometricEnabled()
        
        Timber.d("AuthViewModel initialized with language: ${_preferredLanguage.value}, " +
                "isLanguageSelected: ${_isLanguageSelected.value}, " +
                "isOnboarded: ${_isOnboarded.value}, " +
                "isBiometricEnabled: ${_isBiometricEnabled.value}")
    }

    /**
     * Initialize test data for login demonstration.
     */
    fun initializeTestData() {
        viewModelScope.launch {
            try {
                // Seed the database with demo data
//                userRepository.initializeMockData()
                Timber.d("Demo data initialized successfully")
                
                // Load demo users for dropdown
                loadDemoUsers()
                
                // After initializing demo data, load the saved credentials
                loadSavedCredentials()
            } catch (e: Exception) {
                Timber.e(e, "Failed to initialize demo data")
            }
        }
    }
    
    /**
     * Load demo users for the dropdown selection.
     */
    private suspend fun loadDemoUsers() {
        try {
            val demoUserCredentials = userRepository.getDemoUserCredentials()
            _demoUsers.value = demoUserCredentials
            Timber.d("Loaded ${demoUserCredentials.size} demo users")
        } catch (e: Exception) {
            Timber.e(e, "Failed to load demo users")
        }
    }

    /**
     * Load saved credentials from the database for the login form.
     * This will fetch the most recently used credentials.
     */
    fun loadSavedCredentials() {
        viewModelScope.launch {
            try {
                // Try to get the super_admin user first as it's the most likely to exist
                val superAdmins = userRepository.getUsersByRole("super_admin")
                if (superAdmins.isNotEmpty()) {
                    val user = superAdmins.first()
                    _loginCredentials.value = LoginCredentials(
                        email = user.email ?: "",
                        password = user.password
                    )
                    Timber.d("Loaded saved credentials for super_admin: ${user.email}")
                    return@launch
                }
                
                // If no super_admin, try other roles
                val customers = userRepository.getUsersByRole("customer")
                val drivers = userRepository.getUsersByRole("driver")
                val unionAdmins = userRepository.getUsersByRole("union_admin")
                
                // Choose a user based on priority (customer > driver > union_admin)
                val user = customers.firstOrNull() 
                    ?: drivers.firstOrNull() 
                    ?: unionAdmins.firstOrNull()
                
                user?.let {
                    _loginCredentials.value = LoginCredentials(
                        email = it.email ?: "",
                        password = it.password
                    )
                    Timber.d("Loaded saved credentials for ${it.email}")
                } ?: run {
                    Timber.d("No saved credentials found")
                }
            } catch (e: Exception) {
                Timber.e(e, "Failed to load saved credentials")
            }
        }
    }
    
    /**
     * Set login credentials from a selected demo user.
     * 
     * @param demoUser The selected demo user credential
     */
    fun setDemoUserCredentials(demoUser: DemoUserCredential) {
        _loginCredentials.value = LoginCredentials(
            email = demoUser.email,
            password = demoUser.password
        )
        Timber.d("Set demo credentials for ${demoUser.name} (${demoUser.role})")
    }

    /**
     * Authenticate user with email and password.
     *
     * @param email User's email
     * @param password User's password
     * @param onResult Callback with the authenticated user or null if authentication failed
     */
    fun loginWithEmail(email: String, password: String, onResult: (UserEntity?) -> Unit) {
        viewModelScope.launch {
            try {
                Timber.d("AuthViewModel: Attempting login with email: $email")
                val user = userRepository.loginWithEmail(email, password)
                
                if (user != null) {
                    Timber.d("AuthViewModel: Login successful for user: ${user.userId}")
                    
                    // All database operations should be performed in a single IO context block
                    withContext(Dispatchers.IO) {
                        // Clear any existing logged-in users
                        Timber.d("AuthViewModel: Clearing any existing logged-in users")
                        val currentUser = userRepository.getCurrentUser()
                        if (currentUser != null && currentUser.userId != user.userId) {
                            Timber.d("AuthViewModel: Logging out current user: ${currentUser.userId}")
                            userRepository.updateLoginStatus(currentUser.userId, false)
                        }
                        
                        // Create and save login session
                        val sessionId = UUID.randomUUID().toString()
                        val authToken = UUID.randomUUID().toString()
                        val session = LoginSessionEntity(
                            sessionId = sessionId,
                            userId = user.userId,
                            authToken = authToken,
                            refreshToken = null
                        )
                        userRepository.saveSession(session)
                        Timber.d("AuthViewModel: Created login session: $sessionId for user: ${user.userId}")
                        
                        // Update login status in database
                        Timber.d("AuthViewModel: Updating login status to TRUE for user: ${user.userId}")
                        val loginUpdateSuccess = userRepository.updateLoginStatus(user.userId, true)
                        Timber.d("AuthViewModel: Login status update success: $loginUpdateSuccess")
                        
                        // Get values from SharedPreferences
                        val isLanguageSelected = userPreferencesManager.getIsLanguageSelected()
                        val isOnboarded = userPreferencesManager.getIsOnboarded()
                        Timber.d("AuthViewModel: Values from SharedPreferences - isLanguageSelected: $isLanguageSelected, isOnboarded: $isOnboarded")
                        
                        // Update language and onboarding status in database
                        var languageUpdateSuccess = true
                        var onboardingUpdateSuccess = true
                        
                        if (isLanguageSelected) {
                            Timber.d("AuthViewModel: Updating language selected status to TRUE for user: ${user.userId}")
                            languageUpdateSuccess = userRepository.updateLanguageSelected(user.userId, true)
                            Timber.d("AuthViewModel: Language selected update success: $languageUpdateSuccess")
                        }
                        
                        if (isOnboarded) {
                            Timber.d("AuthViewModel: Updating onboarding status to TRUE for user: ${user.userId}")
                            onboardingUpdateSuccess = userRepository.updateOnboardingStatus(user.userId, true)
                            Timber.d("AuthViewModel: Onboarding status update success: $onboardingUpdateSuccess")
                        }
                        
                        // Verify the updates by fetching the user again
                        val updatedUserCheck = userRepository.getUserById(user.userId)
                        Timber.d("AuthViewModel: After updates - isLoggedIn: ${updatedUserCheck?.isLoggedIn}, isLanguageSelected: ${updatedUserCheck?.isLanguageSelected}, isOnboarded: ${updatedUserCheck?.isOnboarded}")
                        
                        // Log overall success/failure
                        if (loginUpdateSuccess && languageUpdateSuccess && onboardingUpdateSuccess) {
                            Timber.d("AuthViewModel: All database updates successful for user: ${user.userId}")
                        } else {
                            Timber.w("AuthViewModel: Some database updates failed for user: ${user.userId}")
                        }
                    }
                    
                    // Ensure user has a valid name (fallback to email or user ID if name is empty)
                    val updatedUser = if (user.name.isBlank()) {
                        user.copy(name = user.email?.takeIf { it.isNotBlank() } ?: "User ${user.userId.take(8)}")
                    } else {
                        user
                    }
                    
                    // Save the updated user if changes were made
                    if (updatedUser != user) {
                        Timber.d("AuthViewModel: Saving updated user with name: ${updatedUser.name}")
                        userRepository.createUser(updatedUser)
                    }
                    
                    // Update current user in ViewModel
                    _currentUser.value = updatedUser
                    
                    // Update login state
                    _isLoggedIn.value = true
                    
                    // Check if biometric is enabled for this user
                    _isBiometricEnabled.value = user.isBiometricEnabled
                    
                    // Set onboarding and language selection states from SharedPreferences
                    _isOnboarded.value = user.isOnboarded
                    _isLanguageSelected.value = user.isLanguageSelected
                    _preferredLanguage.value = userPreferencesManager.getSelectedLanguage()
                    
                    Timber.d("AuthViewModel: Login successful for ${user.email} with role ${user.role}")
                    Timber.d("AuthViewModel: App state from SharedPreferences: isOnboarded=${_isOnboarded.value}, " +
                            "isLanguageSelected=${_isLanguageSelected.value}, " +
                            "preferredLanguage=${_preferredLanguage.value}")
                    
                    onResult(updatedUser)
                } else {
                    Timber.d("AuthViewModel: Login failed for $email")
                    onResult(null)
                }
            } catch (e: Exception) {
                Timber.e(e, "AuthViewModel: Login failed with exception")
                onResult(null)
            }
        }
    }

    /**
     * Authenticate user with phone number and OTP.
     *
     * @param phoneNumber User's phone number
     * @param otp One-time password
     * @param onResult Callback with the authenticated user or null if authentication failed
     */
    fun loginWithPhone(phoneNumber: String, otp: String, onResult: (UserEntity?) -> Unit) {
        viewModelScope.launch {
            try {
                val isOtpValid = userRepository.verifyOtp(phoneNumber, otp)
                if (isOtpValid) {
                    val user = userRepository.getUserByPhone(phoneNumber)
                    if (user != null) {
                        // First, clear any existing logged-in users
                        val allUsers = userRepository.getAllUsers()
                        allUsers.forEach { existingUser ->
                            if (existingUser.isLoggedIn) {
                                userRepository.updateLoginStatus(existingUser.userId, false)
                            }
                        }
                        
                        // Create and save session
                        val sessionId = UUID.randomUUID().toString()
                        val authToken = UUID.randomUUID().toString()
                        val session = LoginSessionEntity(
                            sessionId = sessionId,
                            userId = user.userId,
                            authToken = authToken,
                            refreshToken = null
                        )
                        userRepository.saveSession(session)
                        
                        // Update login status in database
                        userRepository.updateLoginStatus(user.userId, true)
                        
                        // Get values from SharedPreferences
                        val isLanguageSelected = userPreferencesManager.getIsLanguageSelected()
                        val isOnboarded = userPreferencesManager.getIsOnboarded()
                        
                        // Update language and onboarding status in database
                        if (isLanguageSelected) {
                            userRepository.updateLanguageSelected(user.userId, true)
                        }
                        if (isOnboarded) {
                            userRepository.updateOnboardingStatus(user.userId, true)
                        }
                        
                        // Ensure user has a valid name (fallback to phone number or user ID if name is empty)
                        val updatedUser = if (user.name.isBlank()) {
                            user.copy(name = "User ${user.phoneNumber.takeLast(4)}")
                        } else {
                            user
                        }
                        
                        // Save the updated user if changes were made
                        if (updatedUser != user) {
                            userRepository.createUser(updatedUser)
                        }
                        
                        // Update current user in ViewModel
                        _currentUser.value = updatedUser
                        
                        // Update login state
                        _isLoggedIn.value = true
                        
                        // Check if biometric is enabled for this user
                        _isBiometricEnabled.value = user.isBiometricEnabled
                        
                        // Set onboarding and language selection states from SharedPreferences
                        _isOnboarded.value = isOnboarded
                        _isLanguageSelected.value = isLanguageSelected
                        _preferredLanguage.value = userPreferencesManager.getSelectedLanguage()
                        
                        Timber.d("Phone login successful for ${user.phoneNumber} with role ${user.role}")
                        Timber.d("App state from SharedPreferences: isOnboarded=${_isOnboarded.value}, " +
                                "isLanguageSelected=${_isLanguageSelected.value}, " +
                                "preferredLanguage=${_preferredLanguage.value}")
                        
                        onResult(updatedUser)
                    } else {
                        Timber.d("Phone login failed: User not found for $phoneNumber")
                        onResult(null)
                    }
                } else {
                    Timber.d("Phone login failed: Invalid OTP for $phoneNumber")
                    onResult(null)
                }
            } catch (e: Exception) {
                Timber.e(e, "Phone login failed")
                onResult(null)
            }
        }
    }
    
    /**
     * Update biometric setting for the current user
     * 
     * @param enabled Whether biometric authentication is enabled
     */
    fun updateBiometricSetting(enabled: Boolean) {
        _isBiometricEnabled.value = enabled
        userPreferencesManager.setIsBiometricEnabled(enabled)
        Timber.d("Biometric setting updated to: $enabled")
    }
    
    /**
     * Update biometric enabled status in the database
     * 
     * @param enabled Whether biometric authentication is enabled
     */
    fun updateBiometricEnabledStatus(enabled: Boolean) {
        viewModelScope.launch {
            try {
                // Get current user
                val currentUser = _currentUser.value
                if (currentUser == null) {
                    Timber.e("AuthViewModel: Cannot update biometric status - no current user")
                    return@launch
                }
                
                // Update ViewModel state and SharedPreferences
                _isBiometricEnabled.value = enabled
                userPreferencesManager.setIsBiometricEnabled(enabled)
                
                // Update Room database using UserRepository
                withContext(Dispatchers.IO) {
                    val success = userRepository.updateBiometricStatus(currentUser.userId, enabled)
                    if (success) {
                        Timber.d("AuthViewModel: Successfully updated biometric status in Room database to: $enabled for user: ${currentUser.userId}")
                        
                        // Update the current user object in the ViewModel with the new biometric status
                        _currentUser.value = currentUser.copy(isBiometricEnabled = enabled)
                    } else {
                        Timber.e("AuthViewModel: Failed to update biometric status in Room database for user: ${currentUser.userId}")
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "AuthViewModel: Failed to update biometric status")
            }
        }
    }
    
    /**
     * Get user role from the current user
     * 
     * @return UserRole enum value based on the current user's role string
     */
    fun getCurrentUserRole(): UserRole {
        return when (_currentUser.value?.role) {
            "customer" -> UserRole.CUSTOMER
            "driver" -> UserRole.DRIVER
            "union_admin" -> UserRole.UNION_ADMIN
            "super_admin" -> UserRole.SUPER_ADMIN
            else -> UserRole.CUSTOMER // Default to customer if role is unknown
        }
    }
    
    /**
     * Update user's preferred language
     * 
     * @param languageCode The language code to set as preferred
     */
    fun updateLanguagePreference(languageCode: String) {
        viewModelScope.launch {
            try {
                // Update ViewModel state
                _preferredLanguage.value = languageCode
                _isLanguageSelected.value = true
                
                // Save to SharedPreferences
                userPreferencesManager.setSelectedLanguage(languageCode)
                userPreferencesManager.setIsLanguageSelected(true)
                
                Timber.d("Language preference updated to: $languageCode")
            } catch (e: Exception) {
                Timber.e(e, "Failed to update language preference")
            }
        }
    }
    
    /**
     * Mark onboarding as complete for the current user
     */
    fun completeOnboarding() {
        viewModelScope.launch {
            try {
                _isOnboarded.value = true
                userPreferencesManager.setIsOnboarded(true)
                
                Timber.d("Onboarding marked as complete")
            } catch (e: Exception) {
                Timber.e(e, "Failed to mark onboarding as complete")
            }
        }
    }
    
    /**
     * Reset the password reset state to idle
     */
    fun resetPasswordResetState() {
        _resetPasswordState.value = ResetPasswordState.Idle
    }
    
    /**
     * Send a password reset email to the specified email address
     *
     * @param email The email address to send the reset link to
     */
    fun sendPasswordResetEmail(email: String) {
        viewModelScope.launch {
            _resetPasswordState.value = ResetPasswordState.Loading

            try {
                // Simulate network delay
                delay(1500)

                // In a real app, this would call the repository to send a password reset email
                // For now, we just simulate success
                _resetPasswordState.value = ResetPasswordState.Success("Password reset email sent to $email")
                Timber.d("Password reset email sent to $email")
            } catch (e: Exception) {
                _resetPasswordState.value = ResetPasswordState.Error("Failed to send password reset email: ${e.message}")
                Timber.e(e, "Failed to send password reset email")
            }
        }
    }
}

/**
 * Data class to hold login credentials
 */
data class LoginCredentials(
    val email: String = "",
    val password: String = ""
)
