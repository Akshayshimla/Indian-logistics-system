package com.inls.ui.screens.global

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.inls.R
import com.inls.ui.components.onboarding.*
import com.inls.ui.navigation.NavRoutes
import com.inls.ui.theme.INLSTheme
import com.inls.ui.viewmodels.AuthViewModel
import kotlinx.coroutines.launch

/**
 * Data class representing an onboarding page.
 *
 * @property title The title of the page.
 * @property description The description text of the page.
 * @property features List of features to display (for screens 2 and 3).
 * @property featureIcons List of emoji icons for features (for screens 2 and 3).
 * @property isLanguageSelection Whether this page shows language selection UI (for screen 4).
 * @property buttonText Text to display on the navigation button.
 */
data class OnboardingPage(
    val title: String,
    val description: String = "",
    val features: List<String> = emptyList(),
    val featureIcons: List<String> = emptyList(),
    val isLanguageSelection: Boolean = false,
    val buttonText: String = "Next"
)

@OptIn(ExperimentalFoundationApi::class)
/**
 * Composable function for the onboarding screen.
 *
 * This screen displays a horizontal pager with multiple onboarding pages,
 * each with its own content and styling. It includes animations, page indicators,
 * and navigation buttons. The screen is divided into three sections: a title
 * and description, a list of features with icons, and a call-to-action button.
 * The background of the screen features an animated gradient with floating circles.
 *
 * @param navController Navigation controller for navigating between screens.
 * @param viewModel ViewModel for authentication and user data
 */
@Composable
fun OnboardingScreen(
    navController: NavController,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val onboardingPages = listOf(
        // Screen 1: Welcome
        OnboardingPage(
            title = "Welcome to INLS",
            description = "Your complete logistics solution for Indian truck unions.",
            features = listOf(
                "Streamline your logistics operations",
                "Connect with verified truck unions",
                "Real-time tracking and updates"
            ),
            featureIcons = listOf("🚛", "🤝", "📍"),
            buttonText = "Next"
        ),

        // Screen 2: Book & Track Trips
        OnboardingPage(
            title = "Smart Booking & Tracking",
            description = "Easily book trips, track deliveries, and manage payments.",
            features = listOf(
                "Book & assign trips",
                "Track live delivery",
                "Digital payment & ledger",
                "Real-time notifications"
            ),
            featureIcons = listOf("📅", "📍", "💳", "🔔"),
            buttonText = "Next"
        ),

        // Screen 3: Manage Trips & Fleets Digitally
        OnboardingPage(
            title = "Fleet Management Made Easy",
            description = "Union Admins can manage trips, assign drivers, and view fleet data.",
            features = listOf(
                "Digital trip logbook",
                "Assign drivers",
                "Vehicle management",
                "Performance analytics"
            ),
            featureIcons = listOf("📋", "👤", "🚚", "📊"),
            buttonText = "Get Started"
        )
    )

    val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
    val coroutineScope = rememberCoroutineScope()

    // Create a more vibrant gradient background based on the current page
    val gradientColors = when (pagerState.currentPage) {
        0 -> listOf(
            MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
            MaterialTheme.colorScheme.background
        )

        1 -> listOf(
            MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f),
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.2f),
            MaterialTheme.colorScheme.background
        )

        2 -> listOf(
            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f),
            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.2f),
            MaterialTheme.colorScheme.background
        )

        else -> listOf(
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f),
            MaterialTheme.colorScheme.background
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        // Animated background with floating circles
        AnimatedBackground(
            gradientColors = gradientColors,
            modifier = Modifier.fillMaxSize()
        )
        
        // Main content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Skip button (top right) - only show on first 3 screens
            if (pagerState.currentPage < onboardingPages.size - 1) {
                OnboardingSkipButton(
                    onClick = {
                        coroutineScope.launch {
                            // Mark onboarding as complete and navigate to Login
                            viewModel.completeOnboarding()
                            navController.navigate(NavRoutes.Login.route) {
                                popUpTo(NavRoutes.Onboarding.route) { inclusive = true }
                            }
                        }
                    }
                )
            } else {
                Spacer(modifier = Modifier.height(48.dp))
            }

            // Pager content
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                key = { onboardingPages[it].title }
            ) { page ->
                OnboardingPageContent(
                    page = onboardingPages[page],
                    pagerState = pagerState,
                    pageIndex = page
                )
            }

            // Bottom navigation: Page indicator + Next/Continue button
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Page indicator
                PageIndicator(
                    pageCount = onboardingPages.size,
                    currentPage = pagerState.currentPage,
                    activeColor = MaterialTheme.colorScheme.primary,
                    inactiveColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )

                // Next/Continue button
                val currentPage = onboardingPages[pagerState.currentPage]
                val isLastPage = pagerState.currentPage == onboardingPages.size - 1

                OnboardingNavigationButton(
                    text = currentPage.buttonText,
                    onClick = {
                        if (pagerState.currentPage < onboardingPages.size - 1) {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        } else {
                            coroutineScope.launch {
                                // Mark onboarding as complete and navigate to Login
                                viewModel.completeOnboarding()
                                navController.navigate(NavRoutes.Login.route) {
                                    popUpTo(NavRoutes.Onboarding.route) { inclusive = true }
                                }
                            }
                        }
                    },
                    isLastPage = isLastPage
                )
            }
        }
    }
}