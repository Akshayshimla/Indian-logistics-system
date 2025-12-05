package com.inls.ui.screens.test

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.inls.ui.components.login.forms.PhoneLoginForm
import com.inls.ui.theme.INLSTheme
import com.inls.ui.viewmodels.PhoneLoginState

/**
 * A test screen to verify the OTP flow UI.
 */
@Composable
fun OtpTestScreen() {
    var phoneNumber by remember { mutableStateOf("+919876543210") }
    var otpCode by remember { mutableStateOf("") }
    var otpSent by remember { mutableStateOf(false) }
    var isSendingOtp by remember { mutableStateOf(false) }
    var isVerifyingOtp by remember { mutableStateOf(false) }
    
    // Create a mock state for testing
    var state by remember { 
        mutableStateOf(
            PhoneLoginState(
                phoneNumber = phoneNumber,
                otpCode = otpCode,
                otpSent = otpSent,
                isSendingOtp = isSendingOtp,
                isVerifyingOtp = isVerifyingOtp,
                otpExpiryTime = System.currentTimeMillis() + 5 * 60 * 1000, // 5 minutes
                resendCooldown = System.currentTimeMillis() + 30 * 1000,    // 30 seconds
                lastOtpSentTime = System.currentTimeMillis()
            )
        )
    }
    
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "OTP Flow Test",
                style = MaterialTheme.typography.headlineMedium
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Debug controls
            Button(
                onClick = {
                    otpSent = !otpSent
                    state = state.copy(otpSent = otpSent)
                }
            ) {
                Text(if (otpSent) "Reset OTP Flow" else "Toggle OTP Sent")
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Phone login form
            PhoneLoginForm(
                phoneNumber = phoneNumber,
                onPhoneNumberChange = { 
                    phoneNumber = it
                    state = state.copy(phoneNumber = it)
                },
                otpCode = otpCode,
                onOtpCodeChange = { 
                    otpCode = it
                    state = state.copy(otpCode = it)
                },
                otpSent = otpSent,
                onSendOtpClick = {
                    isSendingOtp = true
                    // Simulate network delay
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        otpSent = true
                        isSendingOtp = false
                        
                        // Update state
                        val currentTime = System.currentTimeMillis()
                        state = state.copy(
                            otpSent = true,
                            isSendingOtp = false,
                            otpExpiryTime = currentTime + 5 * 60 * 1000,
                            resendCooldown = currentTime + 30 * 1000,
                            lastOtpSentTime = currentTime
                        )
                    }, 1500)
                },
                onVerifyOtpClick = {
                    isVerifyingOtp = true
                    state = state.copy(isVerifyingOtp = true)
                    
                    // Simulate verification
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        isVerifyingOtp = false
                        state = state.copy(isVerifyingOtp = false)
                    }, 1500)
                },
                onResendOtpClick = {
                    if (state.canResendOtp) {
                        isSendingOtp = true
                        state = state.copy(isSendingOtp = true)
                        
                        // Simulate network delay
                        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                            isSendingOtp = false
                            
                            // Update state
                            val currentTime = System.currentTimeMillis()
                            state = state.copy(
                                isSendingOtp = false,
                                otpExpiryTime = currentTime + 5 * 60 * 1000,
                                resendCooldown = currentTime + 30 * 1000,
                                lastOtpSentTime = currentTime
                            )
                        }, 1500)
                    }
                },
                isSendingOtp = isSendingOtp,
                isVerifyingOtp = isVerifyingOtp,
                state = state
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OtpTestScreenPreview() {
    INLSTheme {
        OtpTestScreen()
    }
}
