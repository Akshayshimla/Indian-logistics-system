package com.inls.ui.components.dashboard

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * AnimatedProgressIndicator displays a circular progress indicator with animation.
 *
 * @param progress Current progress value (0.0 to 1.0)
 * @param maxProgress Maximum progress value (defaults to 1.0)
 * @param size Size of the circular indicator
 * @param foregroundIndicatorColor Color of the progress arc
 * @param backgroundIndicatorColor Color of the background circle
 * @param indicatorThickness Thickness of the progress arc
 * @param dataValueSuffix Optional suffix to append to the progress value (e.g., "%")
 * @param animationDuration Duration of the progress animation in milliseconds
 */
@Composable
fun AnimatedCircularProgressIndicator(
    progress: Float,
    maxProgress: Float = 1f,
    size: Dp = 200.dp,
    foregroundIndicatorColor: Color = MaterialTheme.colorScheme.primary,
    backgroundIndicatorColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    indicatorThickness: Dp = 12.dp,
    dataValueSuffix: String = "%",
    animationDuration: Int = 1000
) {
    // This is to animate the foreground indicator
    val animatedProgress = remember { Animatable(0f) }
    
    LaunchedEffect(progress) {
        animatedProgress.animateTo(
            targetValue = progress / maxProgress,
            animationSpec = tween(
                durationMillis = animationDuration,
                easing = FastOutSlowInEasing
            )
        )
    }
    
    // This is to start the glow animation
    val glowAnimation = rememberInfiniteTransition(label = "glowAnimation")
    val glowAlpha by glowAnimation.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )
    
    Box(
        modifier = Modifier
            .size(size)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        // Background indicator
        Canvas(
            modifier = Modifier.size(size)
        ) {
            drawCircle(
                color = backgroundIndicatorColor,
                radius = (size.toPx() - indicatorThickness.toPx()) / 2,
                style = Stroke(width = indicatorThickness.toPx())
            )
        }
        
        // Foreground indicator
        Canvas(
            modifier = Modifier.size(size)
        ) {
            val sweepAngle = 360 * animatedProgress.value
            
            drawArc(
                color = foregroundIndicatorColor,
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                style = Stroke(
                    width = indicatorThickness.toPx(),
                    cap = StrokeCap.Round
                )
            )
            
            // Draw glow effect
            drawArc(
                brush = Brush.radialGradient(
                    colors = listOf(
                        foregroundIndicatorColor.copy(alpha = glowAlpha),
                        foregroundIndicatorColor.copy(alpha = 0f)
                    ),
                    center = Offset(
                        x = size.toPx() / 2 + (size.toPx() / 2 - indicatorThickness.toPx() / 2) * 
                            cos((sweepAngle - 90) * PI / 180).toFloat(),
                        y = size.toPx() / 2 + (size.toPx() / 2 - indicatorThickness.toPx() / 2) * 
                            sin((sweepAngle - 90) * PI / 180).toFloat()
                    ),
                    radius = indicatorThickness.toPx() * 2
                ),
                startAngle = -90f,
                sweepAngle = 1f,
                useCenter = false,
                style = Stroke(
                    width = indicatorThickness.toPx() * 2,
                    cap = StrokeCap.Round
                )
            )
        }
        
        // Progress text
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = (animatedProgress.value * 100).toInt().toString(),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = (size.value / 4).sp
                ),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            
            if (dataValueSuffix.isNotEmpty()) {
                Text(
                    text = dataValueSuffix,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * AnimatedLinearProgressIndicator displays a horizontal progress bar with animation.
 *
 * @param progress Current progress value (0.0 to 1.0)
 * @param maxProgress Maximum progress value (defaults to 1.0)
 * @param gradientColors List of colors for the gradient progress bar
 * @param backgroundColor Background color of the progress bar
 * @param height Height of the progress bar
 * @param cornerRadius Corner radius of the progress bar
 * @param animationDuration Duration of the progress animation in milliseconds
 * @param showPercentage Whether to show the percentage text
 */
@Composable
fun AnimatedLinearProgressIndicator(
    progress: Float,
    maxProgress: Float = 1f,
    gradientColors: List<Color> = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.tertiary
    ),
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    height: Dp = 16.dp,
    cornerRadius: Dp = 8.dp,
    animationDuration: Int = 1000,
    showPercentage: Boolean = true
) {
    // This is to animate the foreground indicator
    val animatedProgress = remember { Animatable(0f) }
    
    LaunchedEffect(progress) {
        animatedProgress.animateTo(
            targetValue = progress / maxProgress,
            animationSpec = tween(
                durationMillis = animationDuration,
                easing = FastOutSlowInEasing
            )
        )
    }
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(cornerRadius))
            .background(backgroundColor)
    ) {
        // Progress indicator with gradient
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(animatedProgress.value)
                .clip(RoundedCornerShape(cornerRadius))
                .background(
                    brush = Brush.horizontalGradient(
                        colors = gradientColors
                    )
                )
        )
        
        // Percentage text
        if (showPercentage) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${(animatedProgress.value * 100).toInt()}%",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = (height.value / 1.5).sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * AnimatedStatsBar displays a horizontal bar with a label and value.
 *
 * @param label Label for the stats bar
 * @param value Current value
 * @param maxValue Maximum value
 * @param gradientColors List of colors for the gradient progress bar
 * @param backgroundColor Background color of the progress bar
 * @param height Height of the progress bar
 * @param labelColor Color of the label text
 * @param valueColor Color of the value text
 */
@Composable
fun AnimatedStatsBar(
    label: String,
    value: Float,
    maxValue: Float,
    gradientColors: List<Color> = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.tertiary
    ),
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    height: Dp = 24.dp,
    labelColor: Color = MaterialTheme.colorScheme.onSurface,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = labelColor
            )
            
            Text(
                text = "$value / $maxValue",
                style = MaterialTheme.typography.bodyMedium,
                color = valueColor
            )
        }
        
        AnimatedLinearProgressIndicator(
            progress = value,
            maxProgress = maxValue,
            gradientColors = gradientColors,
            backgroundColor = backgroundColor,
            height = height,
            showPercentage = false
        )
    }
}
