package com.inls.data.repository

import com.inls.data.local.db.INLSDatabase
import com.inls.data.local.db.entity.LoginSessionEntity
import com.inls.data.local.db.entity.UserEntity
import com.inls.data.local.db.seeder.DatabaseSeeder
import com.inls.data.local.db.seeder.DemoUserCredential
import com.inls.data.local.db.seeder.SuperAdminDataSeeder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val database: INLSDatabase,
    private val superAdminDataSeeder: SuperAdminDataSeeder
) {
    private var _databaseSeeder: DatabaseSeeder? = null
    
    // Setter for DatabaseSeeder to break circular dependency
    fun setDatabaseSeeder(databaseSeeder: DatabaseSeeder) {
        _databaseSeeder = databaseSeeder
    }
    
    private val databaseSeeder: DatabaseSeeder
        get() = _databaseSeeder ?: throw IllegalStateException("DatabaseSeeder not initialized. Call setDatabaseSeeder() first.")
    private val userDao = database.userDao()
    private val sessionDao = database.loginSessionDao()

    // User operations
    suspend fun getUserById(userId: String): UserEntity? {
        Timber.d("UserRepository: Getting user by ID $userId")
        return userDao.getUserById(userId)
    }
    
    suspend fun getUserByEmail(email: String): UserEntity? {
        Timber.d("UserRepository: Getting user by email $email")
        return userDao.getUserByEmail(email)
    }
    
    suspend fun getUserByPhone(phone: String): UserEntity? {
        Timber.d("UserRepository: Getting user by phone $phone")
        return userDao.getUserByPhone(phone)
    }
    
    suspend fun getUsersByRole(role: String): List<UserEntity> {
        Timber.d("UserRepository: Getting users by role $role")
        return withContext(Dispatchers.IO) {
            userDao.getUsersByRole(role)
        }
    }
    
    suspend fun getAllUsers(): List<UserEntity> {
        Timber.d("UserRepository: Getting all users")
        return userDao.getAllUsers()
    }
    
    suspend fun createUser(user: UserEntity) {
        Timber.d("UserRepository: Creating user ${user.userId}")
        userDao.upsertUser(user)
        // Verify the user was created
        val createdUser = userDao.getUserById(user.userId)
        Timber.d("UserRepository: User created/updated: ${createdUser != null}")
    }
    
    // Session operations
    suspend fun saveSession(session: LoginSessionEntity) {
        Timber.d("UserRepository: Saving session for user ${session.userId}")
        sessionDao.saveSession(session)
    }
    
    suspend fun getCurrentSession(userId: String): LoginSessionEntity? {
        Timber.d("UserRepository: Getting current session for user $userId")
        return sessionDao.getSessionByUserId(userId)
    }
    
    suspend fun clearSession(userId: String) {
        Timber.d("UserRepository: Clearing session for user $userId")
        sessionDao.clearSession(userId)
    }
    
    suspend fun clearAllSessions() {
        Timber.d("UserRepository: Clearing all sessions")
        sessionDao.clearAllSessions()
    }
    
    // Authentication
    suspend fun loginWithEmail(email: String, password: String): UserEntity? {
        Timber.d("UserRepository: Logging in with email $email")
        return try {
            withContext(Dispatchers.IO) {
                // Log database state before login attempt
                try {
                    val userCount = userDao.getUserCount()
                    Timber.d("UserRepository: Database has $userCount users before login attempt")
                    
                    // Check if the database has the inls_users table
                    val tableExists = database.openHelper.readableDatabase.query(
                        "SELECT name FROM sqlite_master WHERE type='table' AND name='inls_users'"
                    ).use { cursor ->
                        cursor.moveToFirst()
                    }
                    
                    if (!tableExists) {
                        Timber.e("UserRepository: inls_users table does not exist in the database!")
                    }
                } catch (e: Exception) {
                    Timber.e(e, "UserRepository: Error checking database state before login")
                }
                
                // Convert email to lowercase for case-insensitive comparison
                val normalizedEmail = email.lowercase()
                Timber.d("UserRepository: Looking up user with normalized email: $normalizedEmail")
                
                val user = try {
                    userDao.getUserByEmail(normalizedEmail)
                } catch (e: Exception) {
                    Timber.e(e, "UserRepository: Exception when querying user by email: $normalizedEmail")
                    null
                }
                
                if (user == null) {
                    Timber.d("UserRepository: No user found with email: $normalizedEmail")
                    return@withContext null
                }
                
                Timber.d("UserRepository: Found user: ${user.userId}, name: ${user.name}, email: ${user.email}, password length: ${user.password.length}")
                
                val passwordMatches = user.password == password
                if (!passwordMatches) {
                    Timber.d("UserRepository: Password mismatch for user: ${user.userId}")
                    return@withContext null
                }
                
                Timber.d("UserRepository: Login successful for user: ${user.userId}")
                user
            }
        } catch (e: Exception) {
            Timber.e(e, "UserRepository: Exception during loginWithEmail")
            null
        }
    }
    
    suspend fun loginWithPhone(phone: String, password: String): UserEntity? {
        Timber.d("UserRepository: Logging in with phone $phone")
        val user = userDao.getUserByPhone(phone)
        return if (user != null && user.password == password) user else null
    }
    
    // State flag operations
    suspend fun updateLanguageSelected(userId: String, isSelected: Boolean): Boolean {
        Timber.d("UserRepository: Updating language selected for user $userId to $isSelected")
        return try {
            withContext(Dispatchers.IO) {
                userDao.updateLanguageSelected(userId, isSelected)
                // Verify the update
                val updatedUser = userDao.getUserById(userId)
                val success = updatedUser?.isLanguageSelected == isSelected
                if (success) {
                    Timber.d("UserRepository: SUCCESS - Updated language selected for user $userId to $isSelected")
                } else {
                    Timber.e("UserRepository: FAILED - Could not update language selected for user $userId to $isSelected. Current value: ${updatedUser?.isLanguageSelected}")
                }
                success
            }
        } catch (e: Exception) {
            Timber.e(e, "UserRepository: EXCEPTION - Failed to update language selected for user $userId")
            false
        }
    }
    
    suspend fun updateOnboardingStatus(userId: String, isOnboarded: Boolean): Boolean {
        Timber.d("UserRepository: Updating onboarding status for user $userId to $isOnboarded")
        return try {
            withContext(Dispatchers.IO) {
                userDao.updateOnboardingStatus(userId, isOnboarded)
                // Verify the update
                val updatedUser = userDao.getUserById(userId)
                val success = updatedUser?.isOnboarded == isOnboarded
                if (success) {
                    Timber.d("UserRepository: SUCCESS - Updated onboarding status for user $userId to $isOnboarded")
                } else {
                    Timber.e("UserRepository: FAILED - Could not update onboarding status for user $userId to $isOnboarded. Current value: ${updatedUser?.isOnboarded}")
                }
                success
            }
        } catch (e: Exception) {
            Timber.e(e, "UserRepository: EXCEPTION - Failed to update onboarding status for user $userId")
            false
        }
    }
    
    suspend fun updateBiometricStatus(userId: String, isEnabled: Boolean): Boolean {
        Timber.d("UserRepository: Updating biometric status for user $userId to $isEnabled")
        return try {
            withContext(Dispatchers.IO) {
                userDao.updateBiometricStatus(userId, isEnabled)
                // Verify the update
                val updatedUser = userDao.getUserById(userId)
                val success = updatedUser?.isBiometricEnabled == isEnabled
                if (success) {
                    Timber.d("UserRepository: SUCCESS - Updated biometric status for user $userId to $isEnabled")
                } else {
                    Timber.e("UserRepository: FAILED - Could not update biometric status for user $userId to $isEnabled. Current value: ${updatedUser?.isBiometricEnabled}")
                }
                success
            }
        } catch (e: Exception) {
            Timber.e(e, "UserRepository: EXCEPTION - Failed to update biometric status for user $userId")
            false
        }
    }
    
    /**
     * Updates the login status of a user and ensures only one user is logged in at a time
     * @param userId The ID of the user to update
     * @param isLoggedIn Whether the user is logging in (true) or out (false)
     * @return Boolean indicating if the operation was successful
     */
    suspend fun updateLoginStatus(userId: String, isLoggedIn: Boolean): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                Timber.d("UserRepository: Updating login status for user $userId to $isLoggedIn")
                if (isLoggedIn) {
                    // First, log out any currently logged in user
                    val currentUser = userDao.getLoggedInUser()
                    currentUser?.let {
                        Timber.d("UserRepository: Logging out current user ${it.userId}")
                        userDao.updateLoginStatus(it.userId, false)
                    }
                    // Then log in the new user
                    Timber.d("UserRepository: Setting user $userId as logged in")
                    userDao.updateLoginStatus(userId, true)
                    
                    // Verify the update
                    val updatedUser = userDao.getUserById(userId)
                    Timber.d("UserRepository: After update, user $userId isLoggedIn = ${updatedUser?.isLoggedIn}")
                } else {
                    // Just log out the specified user
                    Timber.d("UserRepository: Logging out user $userId")
                    userDao.updateLoginStatus(userId, false)
                }
                true
            } catch (e: Exception) {
                Timber.e(e, "UserRepository: Failed to update login status for user $userId")
                false
            }
        }
    }
    
    suspend fun isLoggedIn(userId: String): Boolean {
        Timber.d("UserRepository: Checking if user $userId is logged in")
        val user = userDao.getUserById(userId)
        return user?.isLoggedIn ?: false
    }
    
    /**
     * Get the currently logged in user, prioritizing driver users
     * @return The currently logged in user or null if no user is logged in
     */
    suspend fun getCurrentUser(): UserEntity? {
        Timber.d("UserRepository: Getting current user")
        return withContext(Dispatchers.IO) {
            try {
                // First, try to get a logged-in driver
                val loggedInDriver = userDao.getUsersByRole("driver").firstOrNull { it.isLoggedIn }
                if (loggedInDriver != null) {
                    Timber.d("UserRepository: Found logged-in driver: ${loggedInDriver.userId}")
                    return@withContext loggedInDriver
                }
                
                // Then try other roles
                val loggedInUser = userDao.getAllUsers().firstOrNull { it.isLoggedIn }
                if (loggedInUser != null) {
                    Timber.d("UserRepository: Found logged-in user: ${loggedInUser.userId}, role: ${loggedInUser.role}")
                    return@withContext loggedInUser
                }
                
                Timber.d("UserRepository: No logged-in user found")
                null
            } catch (e: Exception) {
                Timber.e(e, "UserRepository: Error getting current user")
                null
            }
        }
    }
    
    /**
     * Get a valid user from the database, prioritizing users with names and specific roles
     * @param preferredRole Optional preferred role to look for first
     * @return A valid user or null if no users exist
     */
    suspend fun getValidUser(preferredRole: String? = null): UserEntity? {
        Timber.d("UserRepository: Getting valid user")
        // Try to get a user with the preferred role first
        preferredRole?.let { role ->
            val usersByRole = getUsersByRole(role)
            val validUser = usersByRole.firstOrNull { it.name.isNotBlank() }
            if (validUser != null) return validUser
        }
        
        // Fall back to getting any valid user
        return getCurrentUser() ?: getAllUsers().firstOrNull()
    }
    
    // Demo data initialization using SuperAdminDataSeeder
    suspend fun initializeMockData() {
        Timber.d("UserRepository: Initializing mock data")
        seedSuperAdminData()
    }
    
    // Demo user credentials for testing
    suspend fun getDemoUserCredentials(): List<DemoUserCredential> {
        return try {
            if (_databaseSeeder == null) {
                Timber.w("DatabaseSeeder not initialized yet, returning empty demo credentials list")
                emptyList()
            } else {
                databaseSeeder.getDemoUserCredentials()
            }
        } catch (e: Exception) {
            Timber.e(e, "Error getting demo user credentials")
            emptyList()
        }
    }

    /**
     * Seed SuperAdmin test data including users, unions, trips, payments, and disputes
     */
    suspend fun seedSuperAdminData() = withContext(Dispatchers.IO) {
        Timber.d("UserRepository: Seeding SuperAdmin data")
        superAdminDataSeeder.seedData()
    }
    
    // OTP Management for Phone Authentication
    private val otpCache = mutableMapOf<String, String>()
    
    /**
     * Generate and store a 6-digit OTP for the given phone number
     * @param phoneNumber The phone number to generate OTP for
     * @return The generated OTP
     */
    fun generateOtp(phoneNumber: String): String {
        Timber.d("UserRepository: Generating OTP for phone number $phoneNumber")
        val otp = (100000..999999).random().toString()
        otpCache[phoneNumber] = otp
        return otp
    }
    
    /**
     * Verify if the provided OTP matches the stored OTP for the given phone number
     * @param phoneNumber The phone number to verify OTP for
     * @param otp The OTP to verify
     * @return True if OTP is valid, false otherwise
     */
    fun verifyOtp(phoneNumber: String, otp: String): Boolean {
        Timber.d("UserRepository: Verifying OTP for phone number $phoneNumber")
        return otpCache[phoneNumber] == otp
    }
    
    /**
     * Clear the stored OTP for the given phone number
     * @param phoneNumber The phone number to clear OTP for
     */
    fun clearOtp(phoneNumber: String) {
        Timber.d("UserRepository: Clearing OTP for phone number $phoneNumber")
        otpCache.remove(phoneNumber)
    }
    
    /**
     * Logout the current user by clearing their session and updating login status
     */
    suspend fun logout() {
        Timber.d("UserRepository: Logging out current user")
        val currentUser = getCurrentUser()
        if (currentUser != null) {
            clearSession(currentUser.userId)
            updateLoginStatus(currentUser.userId, false)
        }
    }
    
    /**
     * Get KYC record for a specific user
     * @param userId The ID of the user
     * @return The KYC record entity or null if not found
     */
    suspend fun getKycRecordForUser(userId: String) = withContext(Dispatchers.IO) {
        Timber.d("UserRepository: Getting KYC record for user $userId")
        // This would typically query a KYC DAO, but for now we'll return a mock record
        // based on the user ID to fix compilation errors
        val user = getUserById(userId)
        if (user != null && user.role == "DRIVER") {
            com.inls.data.model.KycRecord(
                kycId = "kyc_${userId}",
                userId = userId,
                status = "APPROVED", // Default to approved for existing drivers
                idProofUrl = "https://example.com/id_proof_$userId.jpg",
                addressProofUrl = "https://example.com/address_proof_$userId.jpg",
                driverLicenseUrl = "https://example.com/driver_license_$userId.jpg",
                vehicleRegistrationUrl = "https://example.com/vehicle_reg_$userId.jpg",
                submittedAt = System.currentTimeMillis() - 86400000, // 1 day ago
                updatedAt = System.currentTimeMillis()
            )
        } else {
            null
        }
    }
}