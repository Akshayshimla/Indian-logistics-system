package com.inls.ui.components.login.forms

import android.annotation.SuppressLint
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import com.inls.ui.theme.INLSTheme
import kotlinx.coroutines.delay

/**
 * A modern OTP verification screen following Material3 design guidelines.
 * This component provides a visually appealing and interactive OTP input experience.
 *
 * @param otpCode Current OTP code value
 * @param onOtpCodeChange Callback when OTP code changes
 * @param onVerifyClick Callback when verify button is clicked
 * @param onResendClick Callback when resend button is clicked
 * @param onBackClick Callback when back button is clicked
 * @param isVerifying Whether verification is in progress
 * @param resendEnabled Whether resend button is enabled
 * @param resendCountdown Countdown timer for resend button in seconds
 * @param modifier Modifier to be applied to the component
 */
@OptIn(ExperimentalComposeUiApi::class)
@SuppressLint("ModifierParameter")
@Composable
fun OtpVerificationScreen(
    otpCode: String,
    onOtpCodeChange: (String) -> Unit,
    onVerifyClick: () -> Unit,
    onResendClick: () -> Unit,
    onBackClick: () -> Unit,
    isVerifying: Boolean = false,
    resendEnabled: Boolean = true,
    resendCountdown: Int = 0,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    rememberCoroutineScope()
    
    // OTP configuration
    val otpDigitsCount = 6
    
    // OTP input focus requesters
    val otpFocusRequesters = remember { List(otpDigitsCount) { FocusRequester() } }
    
    // Auto-focus first OTP field
    LaunchedEffect(Unit) {
        delay(300) // Short delay for animation
        otpFocusRequesters[0].requestFocus()
    }
    
    // Animation for the verification button
    val buttonScale by animateFloatAsState(
        targetValue = if (otpCode.length == otpDigitsCount) 1f else 0.95f,
        animationSpec = tween(300),
        label = "buttonScale"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header with back button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Icon(
                    imageVector = Icons.Outlined.ArrowBack,
                    contentDescription = "Go back",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Text(
                "Verification",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        
        // Instruction text with reduced spacing
        Text(
            text = "Enter the 6-digit code sent to your device",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )
        
        // OTP input boxes with optimized spacing
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally)
        ) {
            // Create OTP digit boxes with adjusted sizing
            for (i in 0 until otpDigitsCount) {
                val digit = if (i < otpCode.length) otpCode[i].toString() else ""
                var isFocused by remember { mutableStateOf(false) }
                val boxColor = when {
                    isFocused -> MaterialTheme.colorScheme.primaryContainer
                    digit.isNotEmpty() -> MaterialTheme.colorScheme.surfaceVariant
                    else -> MaterialTheme.colorScheme.surface
                }
                val borderColor = when {
                    isFocused -> MaterialTheme.colorScheme.primary
                    digit.isNotEmpty() -> MaterialTheme.colorScheme.outline
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                }
                
                Box(
                    modifier = Modifier
                        .size(37.dp)  // Reduced from 45dp for better fit
                        .shadow(
                            elevation = if (isFocused) 3.5.dp else 1.dp,  // Reduced shadow
                            spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        )
                        .clip(RoundedCornerShape(14.dp))
                        .background(boxColor)
                        .border(
                            width = if (isFocused) 3.dp else 1.5.dp,
                            color = borderColor,
                            shape = RoundedCornerShape(13.dp)
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            otpFocusRequesters[i].requestFocus()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(2.dp)
                    ) {
                        // Background for the digit
                        Text(
                            text = if (digit.isNotEmpty()) "•" else "",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 20.sp
                            ),
                            modifier = Modifier.align(Alignment.Center)
                        )
                        
                        // Invisible text field for input
                        BasicTextField(
                            value = TextFieldValue(
                                text = digit,
                                selection = TextRange(digit.length)
                            ),
                            onValueChange = { value ->
                                if (value.text.isEmpty() || value.text.matches(Regex("\\d"))) {
                                    val currentOtp = otpCode.toCharArray().toMutableList()
                                    
                                    // Ensure the list has enough capacity
                                    while (currentOtp.size < i + 1) {
                                        currentOtp.add(' ')
                                    }
                                    
                                    // Update the digit at position i
                                    if (value.text.isNotEmpty()) {
                                        if (i < currentOtp.size) {
                                            currentOtp[i] = value.text[0]
                                        }
                                        
                                        // Auto-move to next field when a digit is entered
                                        if (digit.length == 1 && i < otpDigitsCount - 1) {
                                            otpFocusRequesters[i + 1].requestFocus()
                                        }
                                    } else {
                                        // Backspace pressed on empty field, go back
                                        currentOtp[i] = ' '
                                        if (i > 0) {
                                            otpFocusRequesters[i - 1].requestFocus()
                                        }
                                    }
                                    
                                    // Update the OTP value
                                    onOtpCodeChange(currentOtp.joinToString("").trim())
                                }
                            },
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = Color.Transparent, // Make text transparent
                                textAlign = TextAlign.Center,
                                fontSize = 0.sp // Hide the actual text
                            ),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.NumberPassword,
                                imeAction = if (i == otpDigitsCount - 1) ImeAction.Done else ImeAction.Next
                            ),
                            singleLine = true,
                            cursorBrush = SolidColor(Color.Transparent), // Hide cursor
                            modifier = Modifier
                                .fillMaxSize()
                                .focusRequester(otpFocusRequesters[i])
                                .onFocusChanged { isFocused = it.isFocused }
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(6.dp))
        
        // Verify button with optimized spacing
        Button(
            onClick = {
                focusManager.clearFocus()
                keyboardController?.hide()
                onVerifyClick()
            },
            enabled = otpCode.length == otpDigitsCount && !isVerifying,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(top = 8.dp)
                .scale(buttonScale)
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(28.dp),
                    spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                )
                .clip(RoundedCornerShape(28.dp)),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        ) {
            if (isVerifying) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    "Verify",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        // Compact resend code button with countdown
        TextButton(
            onClick = { if (resendEnabled && resendCountdown <= 0) onResendClick() },
            enabled = resendEnabled && resendCountdown <= 0,
            modifier = Modifier.padding(top = 0.dp),
            colors = ButtonDefaults.textButtonColors(
                contentColor = MaterialTheme.colorScheme.primary,
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
            )
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
            if (resendCountdown > 0) {
                val minutes = resendCountdown / 60
                val seconds = resendCountdown % 60
                Text(
                    text = "Resend code in ",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "$minutes:${"%02d".format(seconds)}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
            } else {
                Text("Resend Code")
            }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OtpVerificationScreenPreview() {
    INLSTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            OtpVerificationScreen(
                otpCode = "123",
                onOtpCodeChange = {},
                onVerifyClick = {},
                onResendClick = {},
                onBackClick = {},
                isVerifying = false,
                resendEnabled = true,
                resendCountdown = 0
            )
        }
    }
}

@Preview(showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
fun OtpVerificationScreenDarkPreview() {
    INLSTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            OtpVerificationScreen(
                otpCode = "123",
                onOtpCodeChange = {},
                onVerifyClick = {},
                onResendClick = {},
                onBackClick = {},
                isVerifying = false,
                resendEnabled = true,
                resendCountdown = 30
            )
        }
    }
}