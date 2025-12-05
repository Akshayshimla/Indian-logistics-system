package com.inls.ui.components.onboarding

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.inls.ui.screens.global.OnboardingPage
import kotlin.math.absoluteValue

/**
 * A composable that displays a single page of the onboarding screen.
 *
 * This component handles the content layout and animations for each onboarding page,
 * including the Lottie animation, title, description, features list, and language selection.
 *
 * @param page The onboarding page to display
 * @param pagerState The pager state to animate with
 * @param pageIndex The index of the page
 * @param onLanguageSelected Callback when the user selects a language
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingPageContent(
    page: OnboardingPage,
    pagerState: PagerState,
    pageIndex: Int,
    onLanguageSelected: (String) -> Unit = {}
) {
    // Animation for page transitions
    val pageOffset = ((pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction).absoluteValue
    
    // Scale and alpha animations based on page offset
    val scale by animateFloatAsState(
        targetValue = if (pageOffset < 0.5) 1f - (0.1f * pageOffset) else 0.95f,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "scale"
    )
    
    val alpha by animateFloatAsState(
        targetValue = if (pageOffset < 0.5) 1f - (0.3f * pageOffset) else 0.85f,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "alpha"
    )
    
    // Add a subtle rotation effect based on page offset
    val rotation by animateFloatAsState(
        targetValue = if (pageOffset < 0.5) pageOffset * -5f else -2.5f,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "rotation"
    )
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                this.scaleX = scale
                this.scaleY = scale
                this.alpha = alpha
                this.rotationZ = rotation
            },
        contentAlignment = Alignment.Center
    ) {
        // Main content column with padding
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {

            // Title with enhanced styling
            Text(
                text = page.title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .graphicsLayer {
                        // Add a subtle shadow effect to the text
//                        shadowElevation = 4f
                    }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Description with enhanced styling
            Text(
                text = page.description,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Features list (for screens 2 and 3) with enhanced scrolling
            if (page.features.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 8.dp, horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    page.features.forEachIndexed { index, feature ->
                        FeatureItem(
                            icon = page.featureIcons.getOrNull(index) ?: "",
                            text = feature,
                            index = index
                        )
                    }
                }
            }
            
            // Language selection (for screen 4) with enhanced styling
            if (page.isLanguageSelection) {
                Spacer(modifier = Modifier.height(16.dp))
                LanguageSelectionContent(
                    onLanguageSelected = onLanguageSelected
                )
            }
        }
    }
}
