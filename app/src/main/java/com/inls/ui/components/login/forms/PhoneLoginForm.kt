package com.inls.ui.components.login.forms

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import android.widget.Toast.makeText
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.inls.BuildConfig
import com.inls.ui.theme.INLSTheme
import com.inls.ui.viewmodels.PhoneLoginState
import kotlinx.coroutines.delay

/**
 * Displays an OTP notification for login purposes.
 *
 * This function creates a notification channel for Android O and above and
 * builds a notification to display the given OTP. If the notification fails
 * due to lack of permission, a toast message is shown instead.
 *
 * @param context The application context used to access system services.
 * @param phone The phone number to which the OTP is sent.
 * @param otp The OTP code to display in the notification.
 */
private fun showOtpNotification(context: Context, phone: String, otp: String) {
    try {
        val channelId = "otp_channel"
        val notificationId = 1

        // Create notification channel for Android O and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "OTP Notifications"
            val descriptionText = "Shows OTP for login"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(channelId, name, importance).apply {
                description = descriptionText
            }
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }

        // Build the notification
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Your OTP for INLS")
            .setContentText("Your OTP code is: $otp")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        // Show the notification
        with(NotificationManagerCompat.from(context)) {
            try {
                notify(notificationId, builder.build())
            } catch (e: SecurityException) {
                // Handle permission issues
                makeText(
                    context,
                    "Notification permission required. OTP: $otp",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    } catch (e: Exception) {
        // Fallback to toast
        makeText(
            context,
            "Failed to show notification. OTP: $otp",
            Toast.LENGTH_LONG
        ).show()
    }
}

/**
 * A modern form component for phone number/OTP login with Material3 design patterns.
 *
 * @param phoneNumber Current phone number value
 * @param onPhoneNumberChange Callback when phone number changes
 * @param otpCode Current OTP code value
 * @param onOtpCodeChange Callback when OTP code changes
 * @param otpSent Whether OTP has been sent
 * @param onSendOtpClick Callback when send OTP button is clicked
 * @param onVerifyOtpClick Callback when verify OTP button is clicked
 * @param onResendOtpClick Callback when resend OTP button is clicked
 * @param isSendingOtp Whether OTP is being sent
 * @param isVerifyingOtp Whether OTP is being verified
 * @param state Phone login state
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun PhoneLoginForm(
    phoneNumber: String,
    onPhoneNumberChange: (String) -> Unit,
    otpCode: String,
    onOtpCodeChange: (String) -> Unit,
    otpSent: Boolean,
    onSendOtpClick: () -> Unit,
    onVerifyOtpClick: () -> Unit,
    onResendOtpClick: () -> Unit,
    isSendingOtp: Boolean,
    isVerifyingOtp: Boolean,
    state: PhoneLoginState
) {
    val inputFieldShape = RoundedCornerShape(16.dp)
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val context = LocalContext.current
    rememberCoroutineScope()

    // Track focus state for enhanced UI feedback
    var isPhoneFocused by remember { mutableStateOf(false) }
    
    // State for OTP expiration and resend cooldown
    val remainingTime = remember { mutableIntStateOf(0) }
    
    // Update remaining time every second when OTP is sent
    LaunchedEffect(otpSent, state.otpExpiryTime, state.resendCooldown) {
        if (otpSent) {
            while (true) {
                val currentTime = System.currentTimeMillis()
                val remainingCooldown = (state.resendCooldown - currentTime).coerceAtLeast(0)
                remainingTime.intValue = (remainingCooldown / 1000).toInt()
                delay(1000)
            }
        }
    }

    // Animated content transition
    AnimatedContent(
        targetState = otpSent,
        transitionSpec = {
            if (targetState) {
                (slideInVertically { height -> height } + fadeIn()).togetherWith(slideOutVertically { height -> -height } + fadeOut())
            } else {
                (slideInVertically { height -> -height } + fadeIn()).togetherWith(slideOutVertically { height -> height } + fadeOut())
            }.using(
                SizeTransform(clip = false)
            )
        },
        label = "PhoneLoginFormAnimation"
    ) { isOtpScreen ->
        if (isOtpScreen) {
            // OTP Verification Screen
            OtpVerificationScreen(
                otpCode = otpCode,
                onOtpCodeChange = onOtpCodeChange,
                onVerifyClick = {
                    onVerifyOtpClick()
                },
                onResendClick = {
                    onResendOtpClick()
                    
                    // For demo purposes, show OTP notification
                    if (BuildConfig.DEBUG) {
                        Handler(Looper.getMainLooper()).postDelayed({
                            showOtpNotification(context, phoneNumber, "123456")
                        }, 1500)
                    }
                },
                onBackClick = {
                    // Reset OTP state and go back to phone input
                    onOtpCodeChange("")
                    onSendOtpClick()
                },
                isVerifying = isVerifyingOtp,
                resendEnabled = !isSendingOtp,
                resendCountdown = remainingTime.intValue,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            // Phone Number Input Form
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // Phone number input with enhanced styling
                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = {
                        // Format phone number and validate
                        val formatted = it.filter { char -> char.isDigit() || char == '+' }
                        if (formatted.length <= 15) { // Reasonable max length for intl numbers
                            onPhoneNumberChange(formatted)
                        }
                    },
                    label = { Text("Phone Number") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Phone,
                            contentDescription = "Phone",
                            tint = if (isPhoneFocused) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    placeholder = { Text("+91 XXXXXXXXXX") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Done
                    ),
                    shape = inputFieldShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        cursorColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isPhoneFocused = it.isFocused }
                )

                // Send OTP Button with optimized styling
                Button(
                    onClick = {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                        onSendOtpClick()
                        
                        // For demo purposes, show OTP notification
                        if (BuildConfig.DEBUG) {
                            Handler(Looper.getMainLooper()).postDelayed({
                                showOtpNotification(context, phoneNumber, "123456")
                            }, 1500)
                        }
                    },
                    enabled = phoneNumber.length >= 10 && !isSendingOtp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .shadow(
                            elevation = 4.dp,
                            shape = RoundedCornerShape(16.dp),
                            spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                        ),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    if (isSendingOtp) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Send,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Send OTP",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
                
                // Test mode indicator for debug builds
                if (BuildConfig.DEBUG) {
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Test Mode Active",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                "OTP will be shown in a notification for testing purposes.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PhoneLoginFormPreview() {
    INLSTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            PhoneLoginForm(
                phoneNumber = "+919876543210",
                onPhoneNumberChange = {},
                otpCode = "",
                onOtpCodeChange = {},
                otpSent = false,
                onSendOtpClick = {},
                onVerifyOtpClick = {},
                onResendOtpClick = {},
                isSendingOtp = false,
                isVerifyingOtp = false,
                state = PhoneLoginState()
            )
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PhoneLoginFormDarkPreview() {
    INLSTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            PhoneLoginForm(
                phoneNumber = "+919876543210",
                onPhoneNumberChange = {},
                otpCode = "123",
                onOtpCodeChange = {},
                otpSent = true,
                onSendOtpClick = {},
                onVerifyOtpClick = {},
                onResendOtpClick = {},
                isSendingOtp = false,
                isVerifyingOtp = false,
                state = PhoneLoginState()
            )
        }
    }
}