package com.inls.ui.screens.global

import android.os.Build
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.inls.R
import com.inls.data.model.UserRole
import com.inls.ui.navigation.NavRoutes
import com.inls.ui.theme.INLSTheme
import com.inls.ui.theme.White
import com.inls.ui.viewmodels.AuthViewModel
import kotlinx.coroutines.delay

/**
 * A composable function that displays the splash screen for the INLS app.
 *
 * This screen includes the app logo, name, a Lottie animation, and transitions
 * to the appropriate next screen based on user state flags. The splash screen
 * features a modern design with animated elements, a smooth gradient background,
 * and a professional layout.
 *
 * @param navController The navigation controller used to manage app navigation.
 * @param viewModel The AuthViewModel to check user state flags.
 */
@Composable
fun SplashScreen(
    navController: NavController,
    viewModel: AuthViewModel = hiltViewModel()
) {
    // Animation states
    val infiniteTransition = rememberInfiniteTransition()
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    // Lottie animation composition
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.moving_truck))
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever
    )

    // Observe user state flags
    val isLanguageSelected by viewModel.isLanguageSelected.collectAsState()
    val isOnboarded by viewModel.isOnboarded.collectAsState()
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()

    // Navigate to appropriate screen after delay based on user state
    LaunchedEffect(key1 = true) {
        delay(2500) // Show splash for 2.5 seconds

        // Determine the next screen based on user state flags according to the flowchart
        val nextRoute = when {
            !isLanguageSelected -> {
                // Language not set, go to language selection
                NavRoutes.LanguageSelection.route
            }

            !isOnboarded -> {
                // Language selected but not onboarded
                NavRoutes.Onboarding.route
            }

            !isLoggedIn -> {
                // Onboarded but not logged in
                NavRoutes.Login.route
            }

            else -> {
                // User is logged in, check biometric setting
                if (viewModel.isBiometricEnabled.value) {
                    NavRoutes.BiometricSetup.route
                } else {
                    // Navigate to appropriate dashboard based on user role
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
                        else -> NavRoutes.Login.route // Fallback if role is not determined
                    }
                }
            }
        }

        // Navigate to the determined route
        navController.navigate(nextRoute) {
            popUpTo(NavRoutes.Splash.route) { inclusive = true }
        }
    }

    // Main content with enhanced UI
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        // Animated background elements
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
        )

        // Main content
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(24.dp)
                .scale(pulseScale)
        ) {
            // App logo container with elevation
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.2f),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .size(120.dp)
                    .padding(8.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    // App name with theme color
                    Text(
                        text = "INLS",
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            letterSpacing = 4.sp,
                            textAlign = TextAlign.Center
                        ),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // App Full name with subtle animation
            Text(
                text = "Indian Logistics System",
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                    fontWeight = FontWeight.Medium
                ),
                modifier = Modifier.padding(bottom = 4.dp)
            )

            // Divider with gradient
            Box(
                modifier = Modifier
                    .height(2.dp)
                    .fillMaxWidth(0.4f)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Lottie Truck Animation with shadow
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.Transparent,
                modifier = Modifier
                    .size(280.dp)
                    .graphicsLayer {
                        scaleX = -1f // Flips horizontally (left → right)
                        // Using shadow from Material3
                        // shadowElevation = 8f
                    }
            ) {
                LottieAnimation(
                    composition = composition,
                    progress = { progress },
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // App tagline with subtle animation
            Text(
                text = "Drive. Deliver. Dominate.",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                    fontStyle = FontStyle.Italic,
                    letterSpacing = 1.sp
                ),
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // Copyright text at the bottom with fade-in animation
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp)
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Text(
                    text = "  ${java.time.Year.now().value} INLS. All rights reserved.",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = White.copy(alpha = 0.7f)
                    ),
                    modifier = Modifier.padding(8.dp)
                )
            }
        }
    }
}

/**
 * A preview of the [SplashScreen] composable function.
 *
 * This preview is configured to show the system UI and a background color.
 * It renders the [SplashScreen] with a mock [NavController].
 */
@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SplashScreenPreview() {
    INLSTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            SplashScreen(navController = rememberNavController())
        }
    }
}