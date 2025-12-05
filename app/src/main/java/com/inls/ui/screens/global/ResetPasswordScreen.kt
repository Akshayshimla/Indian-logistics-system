package com.inls.ui.screens.global

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.inls.ui.components.resetpassword.ResetPasswordAppBar
import com.inls.ui.components.resetpassword.ResetPasswordForm
import com.inls.ui.components.resetpassword.ResetPasswordHeader
import com.inls.ui.components.resetpassword.ResetPasswordSuccess
import com.inls.ui.theme.INLSTheme
import com.inls.ui.viewmodels.AuthViewModel
import com.inls.ui.screens.global.ResetPasswordState

/**
 * Composable screen for resetting password.
 *
 * This screen displays a form for users to enter their email address and request a password reset link.
 * After submitting the form, the screen will display a success message and a button to navigate back to the login screen.
 *
 * @param navController Navigation controller for handling navigation
 * @param viewModel ViewModel that handles the authentication logic
 */
@Composable
fun ResetPasswordScreen(
    navController: NavController,
    viewModel: AuthViewModel = hiltViewModel()
) {
    var email by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    // Collect reset password state
    val resetPasswordState by viewModel.resetPasswordState.collectAsState()
    val resetSent = resetPasswordState is ResetPasswordState.Success
    val isLoading = resetPasswordState is ResetPasswordState.Loading

    // Handle state changes
    LaunchedEffect(resetPasswordState) {
        when (val state = resetPasswordState) {
            is ResetPasswordState.Error -> {
                errorMessage = state.message
                showError = true
            }

            is ResetPasswordState.Success -> {
                email = ""
                showError = false
                focusManager.clearFocus()
            }

            else -> {}
        }
    }

    DisposableEffect(Unit) {
        onDispose { viewModel.resetPasswordResetState() }
    }

    // Background gradient
    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
            MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
        )
    )

    Scaffold(
        topBar = {
            ResetPasswordAppBar(
                onBackClick = { navController.navigateUp() },
                title = if (resetSent) "Check Your Email" else "Reset Password"
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(brush = backgroundGradient)
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Main content card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (resetSent) {
                            // Success state
                            ResetPasswordSuccess(
                                onContinue = { navController.navigateUp() },
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            // Reset form state
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(24.dp)
                            ) {
                                // Header with icon and title
                                ResetPasswordHeader(
                                    modifier = Modifier.fillMaxWidth()
                                )

                                // Reset password form
                                ResetPasswordForm(
                                    email = email,
                                    onEmailChange = { email = it },
                                    onSubmit = { if (email.isNotBlank()) viewModel.sendPasswordResetEmail(email) },
                                    onBackToLogin = { navController.navigateUp() },
                                    isLoading = isLoading,
                                    errorMessage = if (showError) errorMessage else null,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * A preview of the [ResetPasswordScreen] composable function.
 *
 * This preview shows the reset password screen with a mock [NavController].
 * It is configured to display the background for a better visual representation.
 */
@Preview(showBackground = true)
@Composable
fun ResetPasswordScreenPreview() {
    INLSTheme {
        ResetPasswordScreen(navController = rememberNavController())
    }
}

/**
 * A preview of the [ResetPasswordSuccess] composable function.
 *
 * This preview shows the success message and button that are displayed after a
 * password reset email has been sent.
 *
 * The composable function is displayed with a background, padding, and a mock
 * [NavController].
 */
@Preview(showBackground = true)
@Composable
fun ResetPasswordSuccessPreview() {
    INLSTheme {
        ResetPasswordSuccess(
            onContinue = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

/**
 * A preview of the [ResetPasswordForm] composable function.
 *
 * This preview shows the reset password form with an email input field,
 * a submit button, and an error message. The composable function is
 * displayed with a background, padding, and stubs for the callbacks.
 */
@Preview(showBackground = true)
@Composable
fun ResetPasswordFormPreview() {
    INLSTheme {
        ResetPasswordForm(
            email = "user@example.com",
            onEmailChange = {},
            onSubmit = {},
            onBackToLogin = {},
            isLoading = false,
            errorMessage = "This is an error message",
            modifier = Modifier.padding(16.dp)
        )
    }
}

/**
 * A preview of the [ResetPasswordHeader] composable function.
 *
 * This preview shows the reset password header with an icon and title.
 * The composable function is displayed with padding for visual clarity.
 */
@Preview(showBackground = true)
@Composable
fun ResetPasswordHeaderPreview() {
    INLSTheme {
        ResetPasswordHeader(
            modifier = Modifier.padding(16.dp)
        )
    }
}

/**
 * A preview of the [ResetPasswordAppBar] composable function.
 *
 * This preview shows the app bar with a back button and title for the reset
 * password screen. The composable function is displayed with a background and
 * a mock [NavController].
 */
@Preview(showBackground = true)
@Composable
fun ResetPasswordAppBarPreview() {
    INLSTheme {
        ResetPasswordAppBar(
            onBackClick = {},
            title = "Reset Password"
        )
    }
}