package com.inls.data.biometric

/**
 * Interface for biometric authentication
 */
interface BiometricManager {
    /**
     * Check if biometric authentication is available on the device
     * @return true if biometric authentication is available, false otherwise
     */
    fun canAuthenticate(): Boolean
    
    /**
     * Perform biometric authentication
     * @return true if authentication is successful, false otherwise
     */
    suspend fun authenticate(): Boolean
}
