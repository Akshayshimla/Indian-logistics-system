package com.inls.ui.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inls.data.receiver.OtpReceiver
import com.inls.data.repository.UserRepository
import com.inls.data.service.NotificationService
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * Data class representing the state of the phone login screen
 */
data class PhoneLoginState(
    val phoneNumber: String = "",
    val otpCode: String = "",
    val otpSent: Boolean = false,
    val isSendingOtp: Boolean = false,
    val isVerifyingOtp: Boolean = false,
    val errorMessage: String? = null,
    val isLoginSuccessful: Boolean = false,
    val otpExpiryTime: Long = 0L,
    val resendCooldown: Long = 0L,
    val lastOtpSentTime: Long = 0L
) {
    val isOtpExpired: Boolean
        get() = System.currentTimeMillis() > otpExpiryTime && otpExpiryTime > 0L

    val canResendOtp: Boolean
        get() = System.currentTimeMillis() > resendCooldown
}

/**
 * ViewModel for handling phone login and OTP verification
 */
@HiltViewModel
class PhoneLoginViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val notificationService: NotificationService,
    private val otpReceiver: OtpReceiver,
    @ApplicationContext private val context: Context
) : ViewModel(), OtpReceiver.OtpRetrievalListener {

    private val _state = MutableStateFlow(PhoneLoginState())
    val state: StateFlow<PhoneLoginState> = _state.asStateFlow()

    /**
     * Update phone number in the state
     */
    fun updatePhoneNumber(phoneNumber: String) {
        _state.update { it.copy(phoneNumber = phoneNumber, errorMessage = null) }
        
        // If we already have an OTP and phone number is valid, try to auto-verify
        val currentState = state.value
        if (currentState.otpCode.isNotBlank() && phoneNumber.length >= 10) {
            verifyOtp()
        }
    }

    /**
     * Update OTP code in the state
     */
    /**
     * Update OTP code in the state
     * If the OTP reaches 6 digits, auto-verify it
     */
    fun updateOtpCode(otpCode: String) {
        _state.update { it.copy(otpCode = otpCode, errorMessage = null) }
        
        // Auto-verify when OTP length is between 4-8 digits (common OTP lengths)
        if (otpCode.length in 4..8) {
            verifyOtp()
        }
    }

    /**
     * Send OTP to the provided phone number
     */
    fun sendOtp() {
        val currentState = state.value
        val phoneNumber = currentState.phoneNumber

        if (phoneNumber.isBlank() || phoneNumber.length < 10) {
            _state.update { it.copy(errorMessage = "Please enter a valid phone number") }
            return
        }

        _state.update { it.copy(isSendingOtp = true, errorMessage = null) }
        Timber.d("PhoneLoginViewModel", "Sending OTP to $phoneNumber, isSendingOtp=true")

        viewModelScope.launch {
            try {
                // Check if user exists with this phone number
                val user = userRepository.getUserByPhone(phoneNumber)

                if (user == null) {
                    _state.update {
                        it.copy(
                            isSendingOtp = false,
                            errorMessage = "No account found with this phone number"
                        )
                    }
                    Timber.d("PhoneLoginViewModel", "No user found with phone $phoneNumber")
                    return@launch
                }

                // Generate and send OTP
                val otp = (100000..999999).random().toString()
                notificationService.sendOtpNotification(phoneNumber, otp)
                Timber.d("PhoneLoginViewModel", "OTP notification sent to $phoneNumber")

                // Start listening for OTP messages
                otpReceiver.startOtpListener(context, this@PhoneLoginViewModel)

                // Update state with OTP sent status
                val currentTime = System.currentTimeMillis()
                _state.update {
                    it.copy(
                        isSendingOtp = false,
                        otpSent = true,
                        otpCode = "",
                        otpExpiryTime = currentTime + 5 * 60 * 1000, // 5 minutes expiry
                        resendCooldown = currentTime + 30 * 1000,    // 30 seconds cooldown
                        lastOtpSentTime = currentTime,
                        errorMessage = null
                    )
                }
                Timber.d("PhoneLoginViewModel", "State updated: otpSent=true, isSendingOtp=false")

                // Start a coroutine to check OTP expiration
                startOtpExpiryCheck()

            } catch (e: Exception) {
                Timber.e("PhoneLoginViewModel", "Error sending OTP", e)
                _state.update {
                    it.copy(
                        isSendingOtp = false,
                        errorMessage = "Failed to send OTP: ${e.message}"
                    )
                }
            }
        }
    }

    /**
     * Start a coroutine to check OTP expiration
     */
    private fun startOtpExpiryCheck() {
        viewModelScope.launch {
            while (state.value.otpExpiryTime > 0 && System.currentTimeMillis() < state.value.otpExpiryTime) {
                // Update the UI every second to show countdown
                _state.update { it.copy() } // Trigger recomposition
                delay(1000)
            }

            // If we got here, the OTP has expired
            if (state.value.otpExpiryTime > 0) {
                _state.update { it.copy(errorMessage = "OTP has expired. Please request a new one.") }
            }
        }
    }

    /**
     * Resend the OTP to the user's phone number.
     *
     * Will not do anything if the OTP is still within the resend cooldown period.
     */
    fun resendOtp() {
        val currentState = state.value
        if (!currentState.canResendOtp) return

        sendOtp()
    }

    /**
     * Verify the entered OTP
     */
    /**
     * Verify the entered OTP
     */
    fun verifyOtp() {
        val currentState = state.value
        val phoneNumber = currentState.phoneNumber
        val otpCode = currentState.otpCode

        if (otpCode.length !in 4..8) {
            _state.update { it.copy(errorMessage = "Please enter a valid OTP (4-8 digits)") }
            return
        }

        _state.update { it.copy(isVerifyingOtp = true, errorMessage = null) }

        viewModelScope.launch {
            try {
                // Verify OTP
                val isValid = userRepository.verifyOtp(phoneNumber, otpCode)

                if (isValid) {
                    // Get user by phone number
                    val user = userRepository.getUserByPhone(phoneNumber)

                    if (user != null) {
                        // Update login status
                        val loginSuccess = userRepository.updateLoginStatus(user.userId, true)
                        
                        if (loginSuccess) {
                            Timber.d("Successfully updated login status for user ${user.userId}")
                            
                            // Clear OTP
                            userRepository.clearOtp(phoneNumber)

                            // Stop OTP listener
                            otpReceiver.stopOtpListener(context)

                            _state.update {
                                it.copy(
                                    isVerifyingOtp = false,
                                    isLoginSuccessful = true,
                                    errorMessage = null
                                )
                            }
                        } else {
                            Timber.e("Failed to update login status for user ${user.userId}")
                            _state.update {
                                it.copy(
                                    isVerifyingOtp = false,
                                    isLoginSuccessful = false,
                                    errorMessage = "Failed to complete login. Please try again."
                                )
                            }
                        }
                    } else {
                        _state.update {
                            it.copy(
                                isVerifyingOtp = false,
                                errorMessage = "User not found"
                            )
                        }
                    }
                } else {
                    _state.update {
                        it.copy(
                            isVerifyingOtp = false,
                            errorMessage = "Invalid OTP"
                        )
                    }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isVerifyingOtp = false,
                        errorMessage = "Failed to verify OTP: ${e.message}"
                    )
                }
            }
        }
    }

    /**
     * Reset the login state
     */
    fun resetState() {
        _state.update { PhoneLoginState() }
    }

    /**
     * Called when an OTP is received
     * @param otp The received OTP code
     * @return Boolean indicating if the OTP was handled (auto-verified)
     */
    override fun onOtpReceived(otp: String): Boolean {
        // Update the OTP code in the state
        _state.update { it.copy(otpCode = otp) }
        
        // Auto-verify the OTP if we have a valid phone number
        val currentState = state.value
        if (currentState.phoneNumber.isNotBlank() && otp.length in 4..8) {
            Timber.d("Auto-verifying OTP: $otp")
            verifyOtp()
            return true
        }
        return false
    }

    /**
     * Called when OTP retrieval times out
     */
    override fun onOtpTimeout() {
        _state.update {
            it.copy(errorMessage = "OTP retrieval timed out. Please enter manually.")
        }
    }

    /**
     * Called when there's an error retrieving OTP
     */
    override fun onOtpError() {
        _state.update {
            it.copy(errorMessage = "Error retrieving OTP. Please enter manually.")
        }
    }

    /**
     * Clean up resources when ViewModel is cleared
     */
    override fun onCleared() {
        super.onCleared()
        otpReceiver.stopOtpListener(context)
    }
}
