package com.inls.ui.components.login.forms

import android.annotation.SuppressLint
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.inls.BuildConfig
import com.inls.data.local.db.seeder.DemoUserCredential
import com.inls.ui.theme.INLSTheme

/**
 * A modern form component for email/password login with Material3 design patterns.
 *
 * @param email Current email value
 * @param onEmailChange Callback when email changes
 * @param password Current password value
 * @param onPasswordChange Callback when password changes
 * @param onLoginClick Callback when login button is clicked
 * @param onForgotPasswordClick Callback when forgot password is clicked
 * @param isLoading Whether the form is in loading state
 * @param isEmailValid Whether the email is valid
 * @param isPasswordValid Whether the password is valid
 * @param demoUsers List of demo user credentials for the dropdown (only shown in debug builds)
 * @param onDemoUserSelected Callback when a demo user is selected
 * @param modifier Modifier to be applied to the component
 */
@OptIn(ExperimentalComposeUiApi::class)
@SuppressLint("ModifierParameter")
@Composable
fun EmailLoginForm(
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    onLoginClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    isLoading: Boolean,
    isEmailValid: Boolean = true,
    isPasswordValid: Boolean = true,
    demoUsers: List<DemoUserCredential> = emptyList(),
    onDemoUserSelected: (DemoUserCredential) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val inputFieldShape = RoundedCornerShape(16.dp)
    var passwordVisible by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    
    // Track focus state for enhanced UI feedback
    var isEmailFocused by remember { mutableStateOf(false) }
    var isPasswordFocused by remember { mutableStateOf(false) }
    
    // Button animation
    val loginButtonScale by animateFloatAsState(
        targetValue = if (email.isNotEmpty() && password.isNotEmpty()) 1f else 0.95f,
        animationSpec = tween(300),
        label = "loginButtonScale"
    )

    Column(
        modifier = modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Demo user dropdown (only in debug builds)
        if (BuildConfig.DEBUG && demoUsers.isNotEmpty()) {
            DemoUserDropdown(
                demoUsers = demoUsers,
                onUserSelected = onDemoUserSelected,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(8.dp))
        }
        
        // Email field with enhanced styling and validation
        OutlinedTextField(
            value = email,
            onValueChange = onEmailChange,
            label = { Text("Email") },
            placeholder = { Text("Enter your email") },
            leadingIcon = {
                Icon(
                    imageVector = if (isEmailFocused) Icons.Filled.Email else Icons.Outlined.Email,
                    contentDescription = "Email",
                    tint = if (isEmailFocused) 
                        MaterialTheme.colorScheme.primary 
                    else 
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            shape = inputFieldShape,
            isError = !isEmailValid,
            supportingText = {
                if (!isEmailValid) {
                    Text(
                        text = "Please enter a valid email address",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedLabelColor = MaterialTheme.colorScheme.primary,
                cursorColor = MaterialTheme.colorScheme.primary,
                errorBorderColor = MaterialTheme.colorScheme.error,
                errorLabelColor = MaterialTheme.colorScheme.error,
                errorSupportingTextColor = MaterialTheme.colorScheme.error
            ),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { isEmailFocused = it.isFocused }
        )

        // Password field with enhanced styling and validation
        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = { Text("Password") },
            placeholder = { Text("Enter your password") },
            leadingIcon = {
                Icon(
                    imageVector = if (isPasswordFocused) Icons.Filled.Lock else Icons.Outlined.Lock,
                    contentDescription = "Password",
                    tint = if (isPasswordFocused) 
                        MaterialTheme.colorScheme.primary 
                    else 
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) 
                            Icons.Default.VisibilityOff 
                        else 
                            Icons.Default.Visibility,
                        contentDescription = if (passwordVisible) "Hide password" else "Show password",
                        tint = if (isPasswordFocused) 
                            MaterialTheme.colorScheme.primary 
                        else 
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            visualTransformation = if (passwordVisible) 
                VisualTransformation.None 
            else 
                PasswordVisualTransformation(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            shape = inputFieldShape,
            isError = !isPasswordValid,
            supportingText = {
                if (!isPasswordValid) {
                    Text(
                        text = "Password must be at least 6 characters",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedLabelColor = MaterialTheme.colorScheme.primary,
                cursorColor = MaterialTheme.colorScheme.primary,
                errorBorderColor = MaterialTheme.colorScheme.error,
                errorLabelColor = MaterialTheme.colorScheme.error,
                errorSupportingTextColor = MaterialTheme.colorScheme.error
            ),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { isPasswordFocused = it.isFocused }
        )

        // Forgot password link with reduced spacing
        TextButton(
            onClick = onForgotPasswordClick,
            modifier = Modifier
                .align(Alignment.End)
                .padding(vertical = 4.dp)
        ) {
            Text(
                "Forgot Password?",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium
                ),
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Login button with optimized spacing
        Button(
            onClick = {
                focusManager.clearFocus()
                keyboardController?.hide()
                onLoginClick()
            },
            enabled = email.isNotEmpty() && password.isNotEmpty() && !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .shadow(
                    elevation = 4.dp,
                    shape = RoundedCornerShape(16.dp),
                    spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                ),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    "Login",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

/**
 * Preview of the EmailLoginForm component.
 */
@Preview(showBackground = true)
@Composable
private fun EmailLoginFormPreview() {
    INLSTheme {
        Surface(
            color = MaterialTheme.colorScheme.background
        ) {
            EmailLoginForm(
                email = "user@example.com",
                onEmailChange = {},
                password = "password",
                onPasswordChange = {},
                onLoginClick = {},
                onForgotPasswordClick = {},
                isLoading = false,
                demoUsers = listOf(
                    DemoUserCredential("Rahul Sharma", "rahul@example.com", "password123", "customer"),
                    DemoUserCredential("Akshay Gupta", "akshay@inls.com", "admin123", "super_admin")
                ),
                onDemoUserSelected = {},
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * Preview of the EmailLoginForm component in loading state.
 */
@Preview(showBackground = true)
@Composable
private fun EmailLoginFormLoadingPreview() {
    INLSTheme {
        Surface(
            color = MaterialTheme.colorScheme.background
        ) {
            EmailLoginForm(
                email = "user@example.com",
                onEmailChange = {},
                password = "password",
                onPasswordChange = {},
                onLoginClick = {},
                onForgotPasswordClick = {},
                isLoading = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * Preview of the EmailLoginForm component with validation errors.
 */
@Preview(showBackground = true)
@Composable
private fun EmailLoginFormValidationErrorPreview() {
    INLSTheme {
        Surface(
            color = MaterialTheme.colorScheme.background
        ) {
            EmailLoginForm(
                email = "invalid-email",
                onEmailChange = {},
                password = "123",
                onPasswordChange = {},
                onLoginClick = {},
                onForgotPasswordClick = {},
                isLoading = false,
                isEmailValid = false,
                isPasswordValid = false,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
