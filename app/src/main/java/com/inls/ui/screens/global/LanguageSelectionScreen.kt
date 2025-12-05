package com.inls.ui.screens.global

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.inls.data.model.UserRole
import com.inls.ui.components.language.Language
import com.inls.ui.components.language.LanguageAppBar
import com.inls.ui.components.language.LanguageHeader
import com.inls.ui.components.language.LanguageItem
import com.inls.ui.navigation.NavRoutes
import com.inls.ui.theme.INLSTheme
import com.inls.ui.viewmodels.AuthViewModel
import kotlinx.coroutines.launch

/**
 * Composable function for the language selection screen, which displays a list of languages that the user can choose from, and a continue button to navigate back to the previous screen.
 * @param navController Navigation controller for handling navigation
 * @param viewModel ViewModel for authentication and user data
 */
@Composable
fun LanguageSelectionScreen(
    navController: NavController,
    viewModel: AuthViewModel = hiltViewModel()
) {
    // Get available languages from the Language companion object
    val languages = Language.supportedLanguages

    // Get current user
    val currentUser by viewModel.currentUser.collectAsState()

    val isLanguageSelected by viewModel.isLanguageSelected.collectAsState()
    
    // Get preferred language from ViewModel
    val preferredLanguage by viewModel.preferredLanguage.collectAsState()

    // Currently selected language (default to English)
    var selectedLanguage by remember { mutableStateOf(preferredLanguage) }

    // SnackBar host state for showing messages
    val snackBarHostState = remember { SnackbarHostState() }

    // Coroutine scope for launching async operations
    val coroutineScope = rememberCoroutineScope()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                LanguageAppBar(
                    onBackClick = { navController.popBackStack() },
                    title = "Select Language"
                )
            },
            snackbarHost = { SnackbarHost(snackBarHostState) }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Header with title and description
                LanguageHeader()

                // Language list
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    items(languages) { language ->
                        val isSelected = language.code == selectedLanguage

                        // Add a small animation for selection
                        androidx.compose.animation.AnimatedVisibility(
                            visible = true,
                            enter = fadeIn() + slideInVertically(),
                            exit = fadeOut() + slideOutVertically()
                        ) {
                            AnimatedContent(
                                targetState = isSelected,
                                label = "languageItem${language.code}",
                                transitionSpec = {
                                    // Simple fade in/out transition for both states
                                    fadeIn(animationSpec = tween(200)) togetherWith
                                            fadeOut(animationSpec = tween(100))

                                }
                            ) { selected ->
                                LanguageItem(
                                    language = language,
                                    isSelected = selected,
                                    onSelect = { selectedLanguage = language.code },
                                    modifier = Modifier
                                        .padding(horizontal = 16.dp, vertical = 4.dp)
                                        .fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                // Continue button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                // Update user's preferred language
                                viewModel.updateLanguagePreference(selectedLanguage)

                                // Check if user is already onboarded
                                val isOnboarded = viewModel.isOnboarded.value

                                // Navigate to appropriate next screen based on onboarding status
                                val nextRoute = if (!isOnboarded) {
                                    NavRoutes.Onboarding.route
                                } else {
                                    // User is returning and has been onboarded, check login status
                                    val isLoggedIn = viewModel.isLoggedIn.value
                                    if (!isLoggedIn) {
                                        NavRoutes.Login.route
                                    } else {
                                        // User is logged in, check biometric setting
                                        if (viewModel.isBiometricEnabled.value) {
                                            NavRoutes.BiometricSetup.route
                                        } else {
                                            // Navigate based on user role
                                            val user = viewModel.currentUser.value
                                            val userRole = user?.role?.let { role -> 
                                                try {
                                                    UserRole.valueOf(role.uppercase())
                                                } catch (e: IllegalArgumentException) {
                                                    null
                                                }
                                            }
                                            when (userRole) {
                                                UserRole.CUSTOMER -> NavRoutes.CustomerDashboard.route
                                                UserRole.DRIVER -> NavRoutes.DriverDashboard.route
                                                UserRole.UNION_ADMIN -> NavRoutes.UnionAdminDashboard.route
                                                UserRole.SUPER_ADMIN -> NavRoutes.SuperAdminDashboard.route
                                                else -> NavRoutes.Login.route // Fallback
                                            }
                                        }
                                    }
                                }

                                // Navigate to the next screen
                                navController.navigate(nextRoute) {
                                    popUpTo(NavRoutes.LanguageSelection.route) { inclusive = true }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .height(56.dp),
                        enabled = true,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Continue",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }
        }
    }
}

/**
 * A preview of the [LanguageSelectionScreen] composable function.
 *
 * This preview is configured to show the system UI and a background color.
 * It renders the [LanguageSelectionScreen] with a mock [NavController].
 */
@Preview(
    showBackground = true,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    name = "Dark Mode"
)
@Composable
private fun LanguageSelectionScreenDarkPreview() {
    INLSTheme(darkTheme = true) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            val navController = rememberNavController()
            LanguageSelectionScreen(navController = navController)
        }
    }
}

@Preview(
    showBackground = true,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_NO,
    name = "Light Mode"
)
@Composable
private fun LanguageSelectionScreenLightPreview() {
    INLSTheme(darkTheme = false) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            val navController = rememberNavController()
            LanguageSelectionScreen(navController = navController)
        }
    }
}
