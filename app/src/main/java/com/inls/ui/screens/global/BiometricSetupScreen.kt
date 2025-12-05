package com.inls.ui.screens.global

import android.content.res.Configuration
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.inls.ui.components.biometric.BiometricSetupContent
import com.inls.ui.components.biometric.BiometricState
import com.inls.ui.components.biometric.BiometricType
import com.inls.ui.navigation.NavRoutes
import com.inls.ui.navigation.login.LoginNavigation
import com.inls.ui.theme.INLSTheme
import com.inls.ui.viewmodels.AuthViewModel
import com.inls.utils.BiometricAuthState
import com.inls.utils.rememberBiometricAuthManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import timber.log.Timber

private const val ANIMATION_DURATION = 300

/**
 * Biometric setup screen for configuring fingerprint or face authentication
 *
 * Screen for configuring biometric authentication (fingerprint or face recognition).
 *
 * @param navController Navigation controller for navigating to the login screen
 * @param viewModel View model for updating biometric enabled state
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BiometricSetupScreen(
    navController: NavController,
    viewModel: AuthViewModel = hiltViewModel()
) {
    // Biometric authentication manager
    val biometricManager = rememberBiometricAuthManager()

    // UI state
    var selectedBiometricType by remember { mutableStateOf<BiometricState?>(null) }
    var isProcessing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()
    val snackBarHostState = remember { SnackbarHostState() }

    // Observe biometric enabled state from ViewModel
    val isBiometricEnabled by viewModel.isBiometricEnabled.collectAsState()

    // Observe current user from ViewModel
    val currentUser by viewModel.currentUser.collectAsState()

    // Log current user state for debugging
    LaunchedEffect(currentUser) {
        Timber.d("BiometricSetupScreen: Current user state updated - ${currentUser?.userId ?: "null"}, role: ${currentUser?.role ?: "null"}")
    }

    // State to trigger navigation
    var navigationTarget by remember { mutableStateOf<String?>(null) }

    // Handle navigation when navigationTarget changes
    LaunchedEffect(navigationTarget) {
        navigationTarget?.let { route ->
            navController.navigate(route) {
                popUpTo(NavRoutes.Login.route) { inclusive = true }
            }
            navigationTarget = null
        }
    }

    // Check biometric availability
    val biometricInfo = remember { biometricManager.getBiometricInfo() }

    // Available biometric types
    val availableBiometricTypes = remember(biometricInfo) {
        mutableListOf<BiometricType>().apply {
            if (biometricInfo.isFingerprintAvailable) {
                add(
                    BiometricType(
                        "Fingerprint",
                        Icons.Default.Fingerprint,
                        "Quickly unlock with your fingerprint",
                        BiometricState.FINGERPRINT
                    )
                )
            }
            if (biometricInfo.isFaceAvailable) {
                add(
                    BiometricType(
                        "Face Recognition",
                        Icons.Default.Face,
                        "Securely authenticate with your face",
                        BiometricState.FACE
                    )
                )
            }
        }
    }

    // Handle authentication when selected biometric type changes
    LaunchedEffect(selectedBiometricType) {
        val type = selectedBiometricType ?: return@LaunchedEffect
        
        // Skip if not a valid authentication state or already processing
        if (type == BiometricState.IDLE || type == BiometricState.SUCCESS || isProcessing) return@LaunchedEffect

        isProcessing = true
        errorMessage = null

        try {
            // Start biometric authentication
            biometricManager.authenticate(
                title = "Verify your identity",
                subtitle = "Use your ${type.name.lowercase()} to continue",
                description = "Authenticate to enable ${type.name.lowercase()} login"
            ).collect { authState ->
                when (authState) {
                    is BiometricAuthState.Success -> {
                        // Update UI to show success
                        selectedBiometricType = BiometricState.SUCCESS

                        // Update biometric settings in ViewModel and database
                        viewModel.updateBiometricSetting(true)
                        viewModel.updateBiometricEnabledStatus(true)

                        // Show success message
                        coroutineScope.launch {
//                            snackBarHostState.showSnackbar(
//                                message = "${type.name} authentication successful!",
//                                duration = SnackbarDuration.Short
//                            )

                            // Navigate after a short delay to show success message
                            delay(1000)
                            
                            // Use the collected current user state
                            if (currentUser != null) {
                                Timber.d("BiometricSetupScreen: Navigating to dashboard for user role: ${currentUser!!.role}")
                                
                                // Get the appropriate route based on user role
                                val userRole = viewModel.getCurrentUserRole()
                                val route = LoginNavigation.getRouteForRole(userRole)
                                
                                Timber.d("BiometricSetupScreen: Navigating to route: $route for role: $userRole")
                                
                                // Navigate to the appropriate dashboard
                                navController.navigate(route) {
                                    // Clear the back stack up to BiometricSetup
                                    popUpTo(NavRoutes.BiometricSetup.route) { inclusive = true }
                                }
                            } else {
                                Timber.e("BiometricSetupScreen: No current user found, navigating to login")
                                navController.navigate(NavRoutes.Login.route) {
                                    popUpTo(NavRoutes.BiometricSetup.route) { inclusive = true }
                                }
                            }
                        }
                    }

                    is BiometricAuthState.Error -> {
                        errorMessage = "Authentication failed: ${authState.errorMessage}"
                        Timber.e("Biometric error: ${authState.errorCode} - ${authState.errorMessage}")
                        isProcessing = false
                        selectedBiometricType = null
                    }

                    is BiometricAuthState.Failed -> {
                        errorMessage = "Authentication failed. Please try again."
                        isProcessing = false
                        selectedBiometricType = null
                    }

                    is BiometricAuthState.Cancelled -> {
                        // User cancelled, reset state
                        selectedBiometricType = null
                        isProcessing = false
                    }
                }
            }
        } catch (e: Exception) {
            errorMessage = "An error occurred: ${e.localizedMessage}"
            Timber.e(e, "Error during biometric authentication")
        } finally {
            isProcessing = false
        }
    }

    // Show error message if any
    errorMessage?.let { message ->
        LaunchedEffect(message) {
            snackBarHostState.showSnackbar(message)
            // Clear error after showing
            errorMessage = null
        }
    }

    // Animation for the main content
    val contentAlpha by animateFloatAsState(
        targetValue = if (isProcessing) 0.6f else 1f,
        animationSpec = tween(ANIMATION_DURATION),
        label = "contentAlpha"
    )

    Scaffold(
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Secure Your Account",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(MaterialTheme.shapes.medium)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        },
        snackbarHost = { SnackbarHost(snackBarHostState) }
    ) { paddingValues ->
        BiometricSetupContent(
            selectedBiometricType = selectedBiometricType,
            isProcessing = isProcessing,
            availableBiometricTypes = availableBiometricTypes,
            onBiometricTypeSelected = { biometricType ->
                selectedBiometricType = biometricType
            },
            onSkip = {
                // Update biometric status to false when skipped
                viewModel.updateBiometricSetting(false)
                viewModel.updateBiometricEnabledStatus(false)

                // Navigate to appropriate home screen based on user role
                val userRole = viewModel.getCurrentUserRole()
                LoginNavigation.navigateBasedOnRole(userRole, navController)
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        )
    }
}

/**
 * A preview of the [BiometricSetupScreen] composable function.
 *
 * This preview shows the BiometricSetupScreen with a mock NavController,
 * allowing for visual inspection of the screen's UI components and layout.
 */
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Dark Mode")
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_NO, name = "Light Mode")
@Composable
fun BiometricSetupScreenPreview() {
    INLSTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            BiometricSetupScreen(navController = rememberNavController())
        }
    }
}