package com.inls.data.local.db.dao

import androidx.room.*
import com.inls.data.local.db.entity.UserEntity
import timber.log.Timber

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserEntity)

    @Query("SELECT * FROM inls_users WHERE userId = :id")
    suspend fun getUserById(id: String): UserEntity?

    @Query("SELECT * FROM inls_users WHERE LOWER(email) = LOWER(:email)")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM inls_users WHERE phoneNumber = :phone")
    suspend fun getUserByPhone(phone: String): UserEntity?

    @Query("SELECT * FROM inls_users WHERE role = :role")
    fun getUsersByRole(role: String): List<UserEntity>
    
    @Query("SELECT * FROM inls_users ORDER BY role, name")
    suspend fun getAllUsers(): List<UserEntity>

    @Query("DELETE FROM inls_users WHERE userId = :id")
    suspend fun deleteUser(id: String)

    @Query("SELECT * FROM inls_users WHERE isLoggedIn = 1 LIMIT 1")
    suspend fun getLoggedInUser(): UserEntity?
    
    @Transaction
    suspend fun updateLoginStatus(userId: String, isLoggedIn: Boolean) {
        Timber.d("UserDao: Executing updateLoginStatus for user $userId to $isLoggedIn")
        try {
            val beforeUpdate = getUserById(userId)
            Timber.d("UserDao: Before update - user $userId isLoggedIn = ${beforeUpdate?.isLoggedIn}")
            
            updateLoginStatusInternal(userId, isLoggedIn)
            
            val afterUpdate = getUserById(userId)
            Timber.d("UserDao: After update - user $userId isLoggedIn = ${afterUpdate?.isLoggedIn}")
            
            if (afterUpdate?.isLoggedIn == isLoggedIn) {
                Timber.d("UserDao: Login status update SUCCESS for user $userId")
            } else {
                Timber.e("UserDao: Login status update FAILED for user $userId")
            }
        } catch (e: Exception) {
            Timber.e(e, "UserDao: Exception updating login status for user $userId")
        }
    }
    
    @Query("UPDATE inls_users SET isLoggedIn = CASE WHEN userId = :userId THEN :isLoggedIn ELSE 0 END")
    suspend fun updateLoginStatusInternal(userId: String, isLoggedIn: Boolean)
    
    @Transaction
    suspend fun updateLanguageSelected(userId: String, isSelected: Boolean) {
        Timber.d("UserDao: Executing updateLanguageSelected for user $userId to $isSelected")
        try {
            val beforeUpdate = getUserById(userId)
            Timber.d("UserDao: Before update - user $userId isLanguageSelected = ${beforeUpdate?.isLanguageSelected}")
            
            updateLanguageSelectedInternal(userId, isSelected)
            
            val afterUpdate = getUserById(userId)
            Timber.d("UserDao: After update - user $userId isLanguageSelected = ${afterUpdate?.isLanguageSelected}")
            
            if (afterUpdate?.isLanguageSelected == isSelected) {
                Timber.d("UserDao: Language selected update SUCCESS for user $userId")
            } else {
                Timber.e("UserDao: Language selected update FAILED for user $userId")
            }
        } catch (e: Exception) {
            Timber.e(e, "UserDao: Exception updating language selected for user $userId")
        }
    }
    
    @Query("UPDATE inls_users SET isLanguageSelected = :isSelected WHERE userId = :userId")
    suspend fun updateLanguageSelectedInternal(userId: String, isSelected: Boolean)
    
    @Transaction
    suspend fun updateOnboardingStatus(userId: String, isOnboarded: Boolean) {
        Timber.d("UserDao: Executing updateOnboardingStatus for user $userId to $isOnboarded")
        try {
            val beforeUpdate = getUserById(userId)
            Timber.d("UserDao: Before update - user $userId isOnboarded = ${beforeUpdate?.isOnboarded}")
            
            updateOnboardingStatusInternal(userId, isOnboarded)
            
            val afterUpdate = getUserById(userId)
            Timber.d("UserDao: After update - user $userId isOnboarded = ${afterUpdate?.isOnboarded}")
            
            if (afterUpdate?.isOnboarded == isOnboarded) {
                Timber.d("UserDao: Onboarding status update SUCCESS for user $userId")
            } else {
                Timber.e("UserDao: Onboarding status update FAILED for user $userId")
            }
        } catch (e: Exception) {
            Timber.e(e, "UserDao: Exception updating onboarding status for user $userId")
        }
    }
    
    @Query("UPDATE inls_users SET isOnboarded = :isOnboarded WHERE userId = :userId")
    suspend fun updateOnboardingStatusInternal(userId: String, isOnboarded: Boolean)
    
    @Transaction
    suspend fun updateBiometricStatus(userId: String, isEnabled: Boolean) {
        Timber.d("UserDao: Executing updateBiometricStatus for user $userId to $isEnabled")
        try {
            val beforeUpdate = getUserById(userId)
            Timber.d("UserDao: Before update - user $userId isBiometricEnabled = ${beforeUpdate?.isBiometricEnabled}")
            
            updateBiometricStatusInternal(userId, isEnabled)
            
            val afterUpdate = getUserById(userId)
            Timber.d("UserDao: After update - user $userId isBiometricEnabled = ${afterUpdate?.isBiometricEnabled}")
            
            if (afterUpdate?.isBiometricEnabled == isEnabled) {
                Timber.d("UserDao: Biometric status update SUCCESS for user $userId")
            } else {
                Timber.e("UserDao: Biometric status update FAILED for user $userId")
            }
        } catch (e: Exception) {
            Timber.e(e, "UserDao: Exception updating biometric status for user $userId")
        }
    }
    
    @Query("UPDATE inls_users SET isBiometricEnabled = :isEnabled WHERE userId = :userId")
    suspend fun updateBiometricStatusInternal(userId: String, isEnabled: Boolean)
    
    @Query("SELECT COUNT(*) FROM inls_users")
    suspend fun getUserCount(): Int
}