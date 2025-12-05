package com.inls.ui.components.onboarding

import android.annotation.SuppressLint
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

/**
 * A composable that displays a page indicator for the onboarding screen.
 *
 * This component shows a row of dots representing pages, with the current page
 * highlighted. It includes animations for size changes, color transitions, and
 * a pulsating effect for the active indicator.
 *
 * @param pageCount The total number of pages
 * @param currentPage The current page index
 * @param activeColor The color when the indicator is active
 * @param inactiveColor The color when the indicator is inactive
 * @param modifier Modifier to be applied to the component
 */
@SuppressLint("ModifierParameter")
@Composable
fun PageIndicator(
    pageCount: Int,
    currentPage: Int,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    inactiveColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        repeat(pageCount) { page ->
            val isSelected = page == currentPage
            
            // Enhanced animations for the indicators
            val size by animateDpAsState(
                targetValue = if (isSelected) 12.dp else 8.dp,
                animationSpec = tween(300),
                label = "size"
            )
            
            val color by animateColorAsState(
                targetValue = if (isSelected) activeColor else inactiveColor,
                animationSpec = tween(300),
                label = "color"
            )
            
            // Add a subtle pulse animation to the active indicator
            val pulseAnim = rememberInfiniteTransition(label = "pulse")
            val pulseScale by pulseAnim.animateFloat(
                initialValue = 1f,
                targetValue = if (isSelected) 1.2f else 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1000, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "pulseScale"
            )
            
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .graphicsLayer {
                        scaleX = if (isSelected) pulseScale else 1f
                        scaleY = if (isSelected) pulseScale else 1f
                    }
            ) {
                // Glow effect for active indicator
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .size(size * 1.2f)
                            .background(
                                color = activeColor.copy(alpha = 0.3f),
                                shape = CircleShape
                            )
                    )
                }
                
                // Main indicator dot
                Box(
                    modifier = Modifier
                        .size(size)
                        .clip(CircleShape)
                        .background(color)
                )
            }
        }
    }
}
