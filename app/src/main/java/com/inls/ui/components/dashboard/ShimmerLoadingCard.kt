package com.inls.ui.components.dashboard

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * ShimmerLoadingCard displays a card with a shimmer loading effect.
 * This is used as a placeholder while content is loading.
 *
 * @param modifier Modifier for the card
 * @param cornerRadius Corner radius of the card
 * @param contentHeight Height of the shimmer content
 */
@Composable
fun ShimmerLoadingCard(
    modifier: Modifier = Modifier,
    cornerRadius: Int = 16,
    contentHeight: Int = 120
) {
    // Create an infinite transition for the shimmer effect
    val transition = rememberInfiniteTransition(label = "shimmerTransition")
    
    // Animate the position of the shimmer gradient
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1200,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerTranslate"
    )
    
    // Define shimmer colors
    val shimmerColors = listOf(
        Color.LightGray.copy(alpha = 0.3f),
        Color.LightGray.copy(alpha = 0.5f),
        Color.LightGray.copy(alpha = 0.3f)
    )
    
    // Create the shimmer brush
    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(translateAnim - 200, translateAnim - 200),
        end = Offset(translateAnim, translateAnim)
    )
    
    // Create the shimmer card
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(contentHeight.dp),
        shape = RoundedCornerShape(cornerRadius.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Shimmer for title
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .height(20.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(brush)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Shimmer for value
            Box(
                modifier = Modifier
                    .width(80.dp)
                    .height(30.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(brush)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Shimmer for additional content
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(brush)
            )
        }
    }
}

/**
 * ShimmerLoadingGrid displays a grid of shimmer loading cards.
 *
 * @param modifier Modifier for the grid
 * @param itemCount Number of shimmer items to display
 * @param arrangement Arrangement of the items
 */
@Composable
fun ShimmerLoadingGrid(
    modifier: Modifier = Modifier,
    itemCount: Int = 4,
    arrangement: Arrangement.Horizontal = Arrangement.spacedBy(16.dp)
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = arrangement
    ) {
        repeat(itemCount / 2) {
            ShimmerLoadingCard(
                modifier = Modifier.weight(1f),
                contentHeight = 120
            )
        }
    }
    
    Spacer(modifier = Modifier.height(16.dp))
    
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = arrangement
    ) {
        repeat(itemCount - (itemCount / 2)) {
            ShimmerLoadingCard(
                modifier = Modifier.weight(1f),
                contentHeight = 120
            )
        }
    }
}
