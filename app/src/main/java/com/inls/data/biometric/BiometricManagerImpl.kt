package com.inls.data.biometric

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import androidx.biometric.BiometricManager as AndroidBiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Implementation of BiometricManager using Android's BiometricPrompt
 */
@Singleton
class BiometricManagerImpl @Inject constructor(
    private val context: Context
) : BiometricManager {

    private val application = context.applicationContext as Application
    private val activityLifecycleCallback = ActivityLifecycleCallback().apply {
        application.registerActivityLifecycleCallbacks(this)
    }

    /**
     * Check if biometric authentication is available on the device
     */
    override fun canAuthenticate(): Boolean {
        val biometricManager = AndroidBiometricManager.from(context)
        return when (biometricManager.canAuthenticate(AndroidBiometricManager.Authenticators.BIOMETRIC_STRONG)) {
            AndroidBiometricManager.BIOMETRIC_SUCCESS -> true
            else -> false
        }
    }

    /**
     * Perform biometric authentication using the device's biometric prompt.
     * This function checks if biometric authentication is available and attempts
     * to authenticate the user. It suspends until the authentication process completes.
     *
     * @return true if authentication is successful, false otherwise
     * @throws SecurityException if an error occurs during authentication
     */

    override suspend fun authenticate(): Boolean = suspendCancellableCoroutine { continuation ->
        if (!canAuthenticate()) {
            continuation.resume(false)
            return@suspendCancellableCoroutine
        }

        // Get the current activity from the application context
        val activity = (activityLifecycleCallback.getCurrentActivity() as? FragmentActivity)

        if (activity == null) {
            continuation.resume(false)
            return@suspendCancellableCoroutine
        }

        // Show the biometric prompt
        showBiometricPrompt(activity, continuation)
    }

    /**
     * Show the biometric prompt to the user and attempt to authenticate using the given
     * [activity] and [continuation].
     *
     * @param activity The current activity
     * @param continuation The continuation to resume when the authentication process completes
     */
    private fun showBiometricPrompt(
        activity: FragmentActivity,
        continuation: CancellableContinuation<Boolean>
    ) {
        val executor = ContextCompat.getMainExecutor(context)

        val biometricPrompt = BiometricPrompt(
            activity, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    if (errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON ||
                        errorCode == BiometricPrompt.ERROR_CANCELED
                    ) {
                        // User cancelled the authentication
                        continuation.resume(false)
                    } else {
                        // Other error occurred
                        continuation.resumeWithException(SecurityException(errString.toString()))
                    }
                }

                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    continuation.resume(true)
                }
            })

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Biometric Login")
            .setSubtitle("Authenticate to continue")
            .setNegativeButtonText("Cancel")
            .build()

        try {
            biometricPrompt.authenticate(promptInfo)

            // Handle cancellation from the coroutine scope
            continuation.invokeOnCancellation {
                if (continuation.isCancelled) {
                    try {
                        biometricPrompt.cancelAuthentication()
                    } catch (e: Exception) {
                        // Ignore any errors when cancelling
                    }
                }
            }
        } catch (e: Exception) {
            continuation.resume(false)
        }
    }

    /**
     * Activity lifecycle callback to track the current activity
     */
    class ActivityLifecycleCallback : Application.ActivityLifecycleCallbacks {
        private var currentActivity: Activity? = null

        fun getCurrentActivity(): Activity? = currentActivity

        override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
            currentActivity = activity
        }

        override fun onActivityStarted(activity: Activity) {}

        override fun onActivityResumed(activity: Activity) {
            currentActivity = activity
        }

        override fun onActivityPaused(activity: Activity) {}

        override fun onActivityStopped(activity: Activity) {}

        override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}

        override fun onActivityDestroyed(activity: Activity) {
            if (currentActivity == activity) {
                currentActivity = null
            }
        }
    }
}
