package com.inls.ui.components.dashboard

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/**
 * AnimatedStatsBar displays an animated vertical bar for statistics visualization.
 * 
 * @param height The height of the bar
 * @param width The width of the bar (default: 24.dp)
 * @param backgroundColor The color of the bar
 * @param animationDuration Animation duration in milliseconds (default: 1000)
 * @param modifier Additional modifier for the bar
 */
@Composable
fun AnimatedStatsBar(
    height: Dp,
    width: Dp = 24.dp,
    backgroundColor: Color,
    animationDuration: Int = 1000,
    modifier: Modifier = Modifier
) {
    // Animation progress
    val animatedHeight = remember { Animatable(0f) }
    
    // Animate the height when the component is first displayed
    LaunchedEffect(key1 = height) {
        launch {
            animatedHeight.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = animationDuration)
            )
        }
    }
    
    // Create a gradient brush for a more polished look
    val brush = Brush.verticalGradient(
        colors = listOf(
            backgroundColor,
            backgroundColor.copy(alpha = 0.7f)
        )
    )
    
    // The animated bar
    Box(
        modifier = modifier
            .width(width)
            .height(height * animatedHeight.value)
            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
            .background(brush)
    )
}
