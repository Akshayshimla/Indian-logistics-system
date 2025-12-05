package com.inls.ui.screens.global

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.inls.data.model.UserRole
import com.inls.ui.components.login.common.LoginHeader
import com.inls.ui.components.login.common.LoginMethodSelector
import com.inls.ui.components.login.forms.EmailLoginForm
import com.inls.ui.components.login.forms.PhoneLoginForm
import com.inls.ui.components.onboarding.AnimatedBackground
import com.inls.ui.navigation.NavRoutes
import com.inls.ui.navigation.login.LoginNavigation
import com.inls.ui.theme.INLSTheme
import com.inls.ui.viewmodels.AuthViewModel
import com.inls.ui.viewmodels.PhoneLoginViewModel
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Enum class representing the available login methods.
 */
enum class LoginMethod(val title: String) {
    EMAIL("Email"),
    PHONE("Phone")
}

/**
 * A screen that handles user authentication via email/password or phone/OTP.
 * Features a visually appealing animated background and modern Material3 styling.
 *
 * @param navController Navigation controller for screen navigation
 * @param authViewModel Authentication view model
 * @param phoneLoginViewModel Phone login view model
 * @param modifier Modifier to be applied to the component
 */
@SuppressLint("ModifierParameter", "CoroutineCreationDuringComposition")
@Composable
fun LoginScreen(
    navController: NavController,
    authViewModel: AuthViewModel = hiltViewModel(),
    phoneLoginViewModel: PhoneLoginViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val snackBarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var selectedMethod by remember { mutableStateOf(LoginMethod.EMAIL) }
    
    // State for form fields
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    
    // Email validation state
    var isEmailValid by remember { mutableStateOf(true) }
    var isPasswordValid by remember { mutableStateOf(true) }
    
    // Get login credentials from ViewModel
    val loginCredentials by authViewModel.loginCredentials.collectAsState()
    
    // Get demo users from ViewModel (for debug builds)
    val demoUsers by authViewModel.demoUsers.collectAsState()
    
    // Get phone login state from ViewModel
    val phoneLoginState by phoneLoginViewModel.state.collectAsStateWithLifecycle()
    
    // Get current user from ViewModel
    val currentUser by authViewModel.currentUser.collectAsState()
    
    // SnackBar for error messages
    val context = LocalContext.current
    
    // Initialize test data and load saved credentials
    LaunchedEffect(Unit) {
        authViewModel.initializeTestData()
        // Set default phone number when the screen first loads
        phoneLoginViewModel.updatePhoneNumber("+919876543210")
    }
    
    // Update email and password fields when loginCredentials changes
    LaunchedEffect(loginCredentials) {
        loginCredentials?.let {
            email = it.email
            password = it.password
            Timber.d("Loaded credentials from DB: ${it.email}")
        }
    }
    
    // Handle phone login state changes
    LaunchedEffect(phoneLoginState) {
        // Show error messages if any
        phoneLoginState.errorMessage?.let {
            snackBarHostState.showSnackbar(it)
        }
        
        // Handle successful login
        if (phoneLoginState.isLoginSuccessful) {
            // Navigate based on role (for now using DRIVER role for phone login)
            LoginNavigation.navigateBasedOnRole(UserRole.DRIVER, navController)
        }
    }
    
    // Handle navigation when user logs in successfully
    LaunchedEffect(currentUser) {
        currentUser?.let { user ->
            // Navigate based on user role
            val role = when (user.role) {
                "customer" -> UserRole.CUSTOMER
                "driver" -> UserRole.DRIVER
                "union_admin" -> UserRole.UNION_ADMIN
                "super_admin" -> UserRole.SUPER_ADMIN
                else -> UserRole.CUSTOMER
            }
            
            // Check if biometric is enabled
            if (user.isBiometricEnabled) {
                // Navigate directly to role-based dashboard
                LoginNavigation.navigateBasedOnRole(role, navController)
            } else {
                // Navigate to biometric setup
                navController.navigate(NavRoutes.BiometricSetup.route)
            }
        }
    }

    // Define vibrant gradient colors for the background
    val gradientColors = listOf(
        MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f),
        MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f),
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
    )

    Surface(
        modifier = modifier.fillMaxSize(),
        color = Color.Transparent // Transparent to show the animated background
    ) {
        // Animated background with enhanced particle count and colors
        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedBackground(
                gradientColors = gradientColors,
                particleCount = 50, // Increased particle count for richer visuals
                modifier = Modifier.fillMaxSize()
            )
            
            // Main content with animated entrance
            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + slideInVertically(
                    initialOffsetY = { it / 2 },
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Card with elevated styling for main content
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = 0.dp,
                                shape = RoundedCornerShape(24.dp),
                                spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                            ),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 4.dp
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 24.dp)
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(24.dp)
                        ) {
                            // Header with logo and welcome text
                            LoginHeader(
                                modifier = Modifier
                                    .padding(top = 8.dp, bottom = 16.dp)
                            )

                            // Login method selector
                            LoginMethodSelector(
                                selectedMethod = selectedMethod,
                                onMethodSelected = { selectedMethod = it },
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Login form based on selected method
                            when (selectedMethod) {
                                LoginMethod.EMAIL -> {
                                    EmailLoginForm(
                                        email = email,
                                        onEmailChange = { 
                                            email = it
                                            // Validate email format
                                            isEmailValid = validateEmail(it)
                                        },
                                        password = password,
                                        onPasswordChange = { 
                                            password = it 
                                            // Validate password length
                                            isPasswordValid = validatePassword(it)
                                        },
                                        onLoginClick = {
                                            // Validate before login
                                            isEmailValid = validateEmail(email)
                                            isPasswordValid = validatePassword(password)
                                            
                                            if (isEmailValid && isPasswordValid) {
                                                isLoading = true
                                                // Authenticate with email/password
                                                authViewModel.loginWithEmail(email, password) { user ->
                                                    isLoading = false
                                                    if (user == null) {
                                                        // Show error message
                                                        coroutineScope.launch {
                                                            snackBarHostState.showSnackbar("Invalid email or password")
                                                        }
                                                    }
                                                    // Navigation is handled by LaunchedEffect on currentUser
                                                }
                                            } else {
                                                // Show validation error
                                                coroutineScope.launch {
                                                    val errorMessage = when {
                                                        !isEmailValid -> "Please enter a valid email address"
                                                        !isPasswordValid -> "Password must be at least 6 characters"
                                                        else -> "Please check your login details"
                                                    }
                                                    snackBarHostState.showSnackbar(errorMessage)
                                                }
                                            }
                                        },
                                        onForgotPasswordClick = {
                                            navController.navigate(NavRoutes.ResetPassword.route)
                                        },
                                        isLoading = isLoading,
                                        isEmailValid = isEmailValid,
                                        isPasswordValid = isPasswordValid,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                LoginMethod.PHONE -> {
                                    PhoneLoginForm(
                                        phoneNumber = phoneLoginState.phoneNumber,
                                        onPhoneNumberChange = { phoneLoginViewModel.updatePhoneNumber(it) },
                                        otpCode = phoneLoginState.otpCode,
                                        onOtpCodeChange = { phoneLoginViewModel.updateOtpCode(it) },
                                        otpSent = phoneLoginState.otpSent,
                                        onSendOtpClick = { phoneLoginViewModel.sendOtp() },
                                        onVerifyOtpClick = { phoneLoginViewModel.verifyOtp() },
                                        onResendOtpClick = { phoneLoginViewModel.resendOtp() },
                                        isSendingOtp = phoneLoginState.isSendingOtp,
                                        isVerifyingOtp = phoneLoginState.isVerifyingOtp,
                                        state = phoneLoginState
                                    )
                                }
                            }

                        }
                    }
                }
            }
            
            // SnackBar host for error messages
            SnackbarHost(
                hostState = snackBarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            )
        }
    }
}

/**
 * Validates email format using simple pattern matching
 */
private fun validateEmail(email: String): Boolean {
    return email.isNotBlank() && android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
}

/**
 * Validates password length
 */
private fun validatePassword(password: String): Boolean {
    return password.length >= 6
}

/**
 * Preview of the LoginScreen component.
 */
@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    INLSTheme {
        LoginScreen(
            navController = rememberNavController()
        )
    }
}