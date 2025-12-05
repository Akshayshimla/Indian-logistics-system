package com.inls.ui.components.onboarding

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * A composable function to display a feature item with a subtle animation and enhanced styling.
 *
 * @param icon The emoji to display in the feature item.
 * @param text The text to display in the feature item.
 * @param index The index of this feature item in the list, used to calculate the animation delay.
 *
 * The feature item displays the emoji in a circular background with a subtle animation,
 * and the text with enhanced styling. The animation delay is calculated based on the index,
 * to create a staggered appearance in the list.
 *
 * The feature item also features a raised elevation and a rounded corner shape.
 */
@Composable
fun FeatureItem(icon: String, text: String, index: Int = 0) {
    // Animation states
    val infiniteTransition = rememberInfiniteTransition()
    val offsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    
    // Card elevation animation
    val elevation by infiniteTransition.animateFloat(
        initialValue = 4f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    
    // Staggered entry animation
    val alpha by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 600, delayMillis = 100 * index)
    )
    
    // Gradient colors for the card
    val gradient = Brush.horizontalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.1f)
        )
    )
    
    // Card shape with matching shadow and content
    val shape = RoundedCornerShape(16.dp)
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                translationY = offsetY * 0.2f
                this.alpha = alpha
            }
    ) {
        // Background with gradient and blur effect
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(4.dp)
                .background(
                    brush = gradient,
                    shape = shape
                )
                .clip(shape)
        )
        
        // Main card content
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    translationY = offsetY * 0.2f
                }
                .shadow(
                    elevation = elevation.dp,
                    shape = shape,
                    clip = true,
                    spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                ),
            shape = shape,
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(
                width = 2.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Icon with animated background
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                                    Color.Transparent
                                )
                            ),
                            shape = CircleShape
                        )
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = icon,
                        fontSize = 24.sp,
                        modifier = Modifier.graphicsLayer {
                            scaleX = 1f + offsetY * 0.001f
                            scaleY = 1f + offsetY * 0.001f
                        }
                    )
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                // Text with subtle animation
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
