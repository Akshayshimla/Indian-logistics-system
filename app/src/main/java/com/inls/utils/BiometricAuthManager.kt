package com.inls.utils

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators
import androidx.biometric.BiometricPrompt
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import timber.log.Timber

/**
 * Sealed class representing the different states of biometric authentication
 */
sealed class BiometricAuthState {
    data class Error(val errorCode: Int, val errorMessage: String) : BiometricAuthState()
    data object Success : BiometricAuthState()
    data object Failed : BiometricAuthState()
    data object Cancelled : BiometricAuthState()
}

/**
 * Data class containing information about available biometric sensors
 */
data class BiometricInfo(
    val isFingerprintAvailable: Boolean = false,
    val isFaceAvailable: Boolean = false,
    val isIrisAvailable: Boolean = false,
    val hasEnrolledBiometrics: Boolean = false,
    val strength: Int = 0 // 0 = weak, 1 = strong, 2 = device credential
)

/**
 * Manager class for handling biometric authentication
 */
class BiometricAuthManager(private val context: Context) {
    private val biometricManager = BiometricManager.from(context)

    /**
     * Get information about available biometric sensors
     */
    fun getBiometricInfo(): BiometricInfo {
        return BiometricInfo(
            isFingerprintAvailable = isSensorAvailable(Authenticators.BIOMETRIC_WEAK),
            isFaceAvailable = isSensorAvailable(Authenticators.BIOMETRIC_STRONG),
            hasEnrolledBiometrics = hasEnrolledBiometrics(),
            strength = when {
                isSensorAvailable(Authenticators.BIOMETRIC_STRONG) -> 1
                isSensorAvailable(Authenticators.BIOMETRIC_WEAK) -> 0
                else -> -1
            }
        )
    }
    
    /**
     * Authenticate the user using biometrics
     */
    fun authenticate(
        title: String = "Authenticate",
        subtitle: String = "Use your biometric to authenticate",
        description: String = "Place your finger on the sensor or look at the device",
        negativeButtonText: String = "Cancel"
    ): Flow<BiometricAuthState> = callbackFlow {
        val executor = ContextCompat.getMainExecutor(context)
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setDescription(description)
            .setNegativeButtonText(negativeButtonText)
            .setAllowedAuthenticators(Authenticators.BIOMETRIC_STRONG or Authenticators.BIOMETRIC_WEAK)
            .build()
        
        val biometricPrompt = BiometricPrompt(
            context as FragmentActivity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    trySend(BiometricAuthState.Success)
                    close()
                }
                
                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    trySend(BiometricAuthState.Failed)
                }
                
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    if (errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON || 
                        errorCode == BiometricPrompt.ERROR_USER_CANCELED ||
                        errorCode == BiometricPrompt.ERROR_CANCELED) {
                        trySend(BiometricAuthState.Cancelled)
                    } else {
                        trySend(BiometricAuthState.Error(errorCode, errString.toString()))
                    }
                    close()
                }
            })
        
        // Start authentication
        biometricPrompt.authenticate(promptInfo)
        
        // Clean up when the flow is cancelled
        awaitClose {
            try {
                biometricPrompt.cancelAuthentication()
            } catch (e: Exception) {
                Timber.e(e, "Error cancelling biometric authentication")
            }
        }
    }.distinctUntilChanged()
    
    private fun isSensorAvailable(authenticators: Int): Boolean {
        return biometricManager.canAuthenticate(authenticators) == BiometricManager.BIOMETRIC_SUCCESS
    }
    
    private fun hasEnrolledBiometrics(): Boolean {
        return biometricManager.canAuthenticate(
            Authenticators.BIOMETRIC_STRONG or Authenticators.BIOMETRIC_WEAK
        ) == BiometricManager.BIOMETRIC_SUCCESS
    }
}

/**
 * Composable function to get the BiometricAuthManager
 */
@Composable
fun rememberBiometricAuthManager(): BiometricAuthManager {
    val context = LocalContext.current
    return remember { BiometricAuthManager(context) }
}