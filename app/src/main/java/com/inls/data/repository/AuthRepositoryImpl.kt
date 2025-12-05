package com.inls.data.repository

import android.content.SharedPreferences
import androidx.core.content.edit
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.inls.data.biometric.BiometricManager
import com.inls.data.model.User
import com.inls.data.model.UserRole
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

/**
 * Implementation of AuthRepository using Firebase Authentication
 */
@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val sharedPreferences: SharedPreferences,
    private val biometricManager: BiometricManager
) : AuthRepository {

    companion object {
        private const val USERS_COLLECTION = "users"
    }

    /**
     * Register a new user with email and password
     */
    override suspend fun register(
        email: String,
        password: String,
        name: String,
        phoneNumber: String
    ): Result<User> = try {
        // Create user in Firebase Authentication
        val authResult = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
        val userId = authResult.user?.uid ?: throw IllegalStateException("User ID is null after registration")
        
        // Create user in Firestore
        val user = User(
            id = userId,
            name = name,
            email = email,
            phone = phoneNumber,
            role = UserRole.CUSTOMER, // Default role for new users
            isVerified = false,
            preferredLanguage = "en"
        )
        
        // Save user to Firestore
        firestore.collection(USERS_COLLECTION)
            .document(userId)
            .set(user)
            .await()
            
        Result.success(user)
    } catch (e: Exception) {
        Result.failure(e)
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
    
    /**
     * Get the currently selected language
     * @return ISO language code of the selected language
     */
    override suspend fun getSelectedLanguage(): String {
        // Default to English if not set
        return sharedPreferences.getString("language", "en") ?: "en"
    }
    
    /**
     * Update biometric authentication setting
     * @param enabled Whether biometric authentication is enabled
     */
    override suspend fun updateBiometricSetting(enabled: Boolean): Result<Unit> = try {
        // In a real implementation, this would update the biometric setting in Firebase
        // For now, we'll just return success
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    /**
     * Check if biometric authentication is enabled for the current user
     * @return true if biometric authentication is enabled, false otherwise
     */
    override suspend fun isBiometricEnabled(): Boolean {
        // In a real implementation, this would check the biometric setting in Firebase
        // For now, we'll just return false
        return false
    }
    
    /**
     * Update user's preferred language
     */
    override suspend fun updateLanguagePreference(languageCode: String): Result<Unit> = try {
        sharedPreferences.edit { putString("language", languageCode) }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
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

    /**
     * Login with email and password
     */
    override suspend fun login(email: String, password: String): Result<User> = try {
        val authResult = firebaseAuth.signInWithEmailAndPassword(email, password).await()
        val userId =
            authResult.user?.uid ?: throw IllegalStateException("User ID is null after login")
        val user = getUserFromFirestore(userId)
        Result.success(user)
    } catch (e: FirebaseAuthInvalidUserException) {
        Result.failure(Exception("User not found. Please check your email."))
    } catch (e: FirebaseAuthInvalidCredentialsException) {
        Result.failure(Exception("Invalid credentials. Please check your email and password."))
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Send password reset email
     */
    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> = try {
        firebaseAuth.sendPasswordResetEmail(email).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Get the current logged-in user
     */
    override fun getCurrentUser(): Flow<User?> = callbackFlow {
        val authStateListener = FirebaseAuth.AuthStateListener { auth ->
            val firebaseUser = auth.currentUser
            if (firebaseUser != null) {
                try {
                    // Get user data from Firestore
                    firestore.collection(USERS_COLLECTION)
                        .document(firebaseUser.uid)
                        .get()
                        .addOnSuccessListener { document ->
                            if (document != null && document.exists()) {
                                val role = document.getString("role")?.let {
                                    when (it) {
                                        "CUSTOMER" -> UserRole.CUSTOMER
                                        "DRIVER" -> UserRole.DRIVER
                                        "ADMIN" -> UserRole.UNION_ADMIN
                                        "SUPER_ADMIN" -> UserRole.SUPER_ADMIN
                                        else -> UserRole.CUSTOMER
                                    }
                                } ?: UserRole.CUSTOMER

                                val user = User(
                                    id = firebaseUser.uid,
                                    email = firebaseUser.email ?: "",
                                    name = firebaseUser.displayName ?: document.getString("name") ?: "",
                                    phone = firebaseUser.phoneNumber ?: document.getString("phone") ?: "",
                                    role = role,
                                    isVerified = firebaseUser.isEmailVerified,
                                    profilePictureUrl = document.getString("profilePictureUrl"),
                                    preferredLanguage = document.getString("preferredLanguage") ?: "en"
                                )
                                trySend(user)
                            } else {
                                trySend(null)
                            }
                        }
                        .addOnFailureListener {
                            trySend(null)
                        }
                } catch (e: Exception) {
                    trySend(null)
                }
            } else {
                trySend(null)
            }
        }

        firebaseAuth.addAuthStateListener(authStateListener)

        awaitClose {
            firebaseAuth.removeAuthStateListener(authStateListener)
        }
    }

    /**
     * Logout the current user
     */
    override suspend fun logout() {
        firebaseAuth.signOut()
    }

    /**
     * Start phone number verification process
     */
    override suspend fun startPhoneNumberVerification(phoneNumber: String): Result<String> =
        suspendCoroutine { continuation ->
            try {
                val options = PhoneAuthOptions.newBuilder(firebaseAuth)
                    .setPhoneNumber(phoneNumber)
                    .setTimeout(60L, TimeUnit.SECONDS)
                    .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                            // Auto-verification completed, but we won't handle this here
                            // as we want the user to enter the code manually
                        }

                        override fun onVerificationFailed(e: FirebaseException) {
                            continuation.resume(Result.failure(e))
                        }

                        override fun onCodeSent(
                            verificationId: String,
                            token: PhoneAuthProvider.ForceResendingToken
                        ) {
                            continuation.resume(Result.success(verificationId))
                        }
                    })
                    .build()

                PhoneAuthProvider.verifyPhoneNumber(options)
            } catch (e: Exception) {
                continuation.resume(Result.failure(e))
            }
        }

    /**
     * Verify phone number with OTP code
     */
    override suspend fun verifyPhoneNumberWithCode(
        verificationId: String,
        code: String
    ): Result<User> = try {
        val credential = PhoneAuthProvider.getCredential(verificationId, code)
        val authResult = firebaseAuth.signInWithCredential(credential).await()
        val userId =
            authResult.user?.uid ?: throw IllegalStateException("User ID is null after phone auth")

        // Check if user exists in Firestore, if not create a new user
        val user = try {
            getUserFromFirestore(userId)
        } catch (e: Exception) {
            // User doesn't exist in Firestore, create a new user
            val phoneNumber = authResult.user?.phoneNumber ?: ""
            createNewUserInFirestore(userId, phoneNumber = phoneNumber)
        }

        Result.success(user)
    } catch (e: FirebaseAuthInvalidCredentialsException) {
        Result.failure(Exception("Invalid verification code"))
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Authenticate user using biometric authentication
     */
    override suspend fun authenticateWithBiometrics(): Result<User> {
        return try {
            // Check if biometric is enabled
            if (!isBiometricEnabled()) {
                return Result.failure(Exception("Biometric authentication is not enabled"))
            }

            // Perform biometric authentication
            val authenticated = biometricManager.authenticate()

            if (authenticated) {
                // If authenticated, get the current user
                val currentUser = firebaseAuth.currentUser
                    ?: return Result.failure(Exception("No user is currently logged in"))

                val user = getUserFromFirestore(currentUser.uid)
                Result.success(user)
            } else {
                Result.failure(Exception("Biometric authentication failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Helper method to get user data from Firestore
     */
    private suspend fun getUserFromFirestore(userId: String): User {
        val documentSnapshot = firestore.collection(USERS_COLLECTION)
            .document(userId)
            .get()
            .await()

        if (!documentSnapshot.exists()) {
            throw Exception("User not found in database")
        }

        val role = documentSnapshot.getString("role")?.let {
            when (it) {
                "CUSTOMER" -> UserRole.CUSTOMER
                "DRIVER" -> UserRole.DRIVER
                "ADMIN" -> UserRole.UNION_ADMIN
                "SUPER_ADMIN" -> UserRole.SUPER_ADMIN
                else -> UserRole.CUSTOMER
            }
        } ?: UserRole.CUSTOMER

        return User(
            id = userId,
            email = documentSnapshot.getString("email") ?: "",
            name = documentSnapshot.getString("name") ?: "",
            phone = documentSnapshot.getString("phone") ?: "",
            role = role,
            isVerified = documentSnapshot.getBoolean("isVerified") ?: false,
            profilePictureUrl = documentSnapshot.getString("profilePictureUrl"),
            preferredLanguage = documentSnapshot.getString("preferredLanguage") ?: "en"
        )
    }

    /**
     * Helper method to create a new user in Firestore
     */
    private suspend fun createNewUserInFirestore(
        userId: String,
        email: String = "",
        name: String = "",
        phoneNumber: String = ""
    ): User {
        val user = User(
            id = userId,
            email = email,
            name = name,
            phone = phoneNumber,
            role = UserRole.CUSTOMER, // Default role for new users
            isVerified = false,
            preferredLanguage = "en"
        )

        val userData = hashMapOf(
            "email" to user.email,
            "name" to user.name,
            "phone" to user.phone,
            "isVerified" to user.isVerified,
            "preferredLanguage" to user.preferredLanguage,
            "profilePictureUrl" to user.profilePictureUrl,
            "role" to when (user.role) {
                UserRole.CUSTOMER -> "CUSTOMER"
                UserRole.DRIVER -> "DRIVER"
                UserRole.UNION_ADMIN -> "ADMIN"
                UserRole.SUPER_ADMIN -> "SUPER_ADMIN"
//                else -> "CUSTOMER"
            }
        )

        firestore.collection(USERS_COLLECTION)
            .document(userId)
            .set(userData)
            .await()

        return user
    }
}
