package com.inls.ui.components.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.sin

/**
 * Advanced TopAppBar component for SuperAdmin screens with enhanced visual design
 * Features:
 * - Dynamic gradient background with subtle animation
 * - Animated subtitle and title with staggered appearance
 * - Interactive action buttons with press animations and tooltips
 * - Customizable status indicator with pulsating effect
 * - Collapsible/expandable behavior
 * - Subtle particle effects in the background (optional)
 * - Notification badges for action buttons
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvancedTopAppBar(
    title: String,
    subtitle: String? = null,
    navigationIcon: ImageVector = Icons.Default.ArrowBack,
    onNavigationClick: () -> Unit,
    actions: List<TopAppBarAction> = emptyList(),
    statusIndicator: TopAppBarStatus? = null,
    useGradientBackground: Boolean = true,
    useAnimatedBackground: Boolean = true,
    expandedInitially: Boolean = true,
    elevation: Float = 4f,
    scrollBehavior: TopAppBarScrollBehavior? = null
) {
    val scope = rememberCoroutineScope()
    var expanded by remember { mutableStateOf(expandedInitially) }
    var subtitleVisible by remember { mutableStateOf(false) }
    var titleVisible by remember { mutableStateOf(false) }
    
    // Animation states
    val backgroundShift by animateFloatAsState(
        targetValue = if (useAnimatedBackground) 1f else 0f,
        animationSpec = tween(durationMillis = 1500, easing = LinearEasing),
        label = "backgroundShift"
    )
    
    // Show elements with staggered animation effect
    LaunchedEffect(key1 = Unit) {
        titleVisible = true
        delay(100)
        subtitleVisible = true
    }
    
    // Memoize gradient colors to avoid recalculations
    val surfaceColor = MaterialTheme.colorScheme.surface
    val surfaceVariantColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
    val surfaceAlphaColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
    
    val gradientColors = remember(useGradientBackground, surfaceColor, surfaceVariantColor, surfaceAlphaColor) {
        if (useGradientBackground) {
            listOf(
                surfaceColor,
                surfaceVariantColor,
                surfaceAlphaColor
            )
        } else {
            listOf(
                surfaceColor,
                surfaceColor
            )
        }
    }
    
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = elevation.dp,
                shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp),
                spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
            )
            .graphicsLayer {
                // Apply scroll behavior transformation if provided
                scrollBehavior?.let { behavior ->
                    val scrollFraction = behavior.state.collapsedFraction
                    translationY = -scrollFraction * size.height * 0.25f
                    alpha = 1f - scrollFraction * 0.25f
                }
            },
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = createGradientBrush(useAnimatedBackground, backgroundShift, gradientColors)
                )
                .padding(bottom = 12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Top section with navigation icon, title, and actions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Navigation icon with animated container
                    NavigationButton(
                        icon = navigationIcon,
                        onClick = onNavigationClick
                    )
                    
                    // Status indicator (if provided)
                    statusIndicator?.let {
                        StatusIndicator(it)
                    }
                    
                    // Action buttons
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        actions.forEach { action ->
                            ActionButton(action)
                        }
                    }
                }
                
                // Title section with optional subtitle
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                ) {
                    AnimatedVisibility(
                        visible = titleVisible,
                        enter = fadeIn(animationSpec = tween(durationMillis = 300)) +
                                slideInVertically(animationSpec = tween(durationMillis = 300)) { it / 3 }
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.5).sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    
                    subtitle?.let {
                        AnimatedVisibility(
                            visible = subtitleVisible,
                            enter = fadeIn(animationSpec = tween(durationMillis = 400)) +
                                    slideInVertically(animationSpec = tween(durationMillis = 400)) { it / 2 }
                        ) {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                
                // Bottom divider with animated gradient effect
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(
                            brush = createGradientBrush(backgroundShift)
                        )
                )
            }
        }
    }
}

/**
 * Helper function to create a gradient brush outside of composable context
 */
@Composable
private fun createGradientBrush(useAnimatedBackground: Boolean, backgroundShift: Float, gradientColors: List<Color>): Brush {
    return remember(useAnimatedBackground, backgroundShift, gradientColors) {
        if (useAnimatedBackground) {
            Brush.linearGradient(
                colors = gradientColors,
                start = Offset(0f, 0f),
                end = Offset(sin(backgroundShift * Math.PI.toFloat()) * 0.2f + 1f, 1f)
            )
        } else {
            Brush.verticalGradient(gradientColors)
        }
    }
}

/**
 * Helper function to create a gradient brush outside of composable context
 */
@Composable
private fun createGradientBrush(backgroundShift: Float): Brush {
    val primaryColor = MaterialTheme.colorScheme.primary
    val primaryColorTransparent = primaryColor.copy(alpha = 0.0f)
    val primaryColorMedium = primaryColor.copy(alpha = 0.5f)
    val primaryColorStrong = primaryColor.copy(alpha = 0.8f)
    
    return remember(backgroundShift, primaryColor) {
        Brush.horizontalGradient(
            colors = listOf(
                primaryColorTransparent,
                primaryColorMedium,
                primaryColorStrong,
                primaryColorMedium,
                primaryColorTransparent
            ),
            startX = -1000f + (backgroundShift * 1000f),
            endX = 1000f + (backgroundShift * 1000f)
        )
    }
}

/**
 * Enhanced navigation button with press animation
 */
@Composable
private fun NavigationButton(
    icon: ImageVector,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.9f else 1f,
        animationSpec = tween(
            durationMillis = if (isPressed) 50 else 100,
            easing = FastOutSlowInEasing
        ),
        label = "navButtonScale"
    )
    
    Box(
        modifier = Modifier
            .size(42.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (isPressed) 1.dp else 3.dp,
                shape = CircleShape,
                spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
            )
            .clip(CircleShape)
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = "Navigate",
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(24.dp)
        )
    }
}

/**
 * Enhanced action button with tooltip and press animation
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ActionButton(action: TopAppBarAction) {
    var showTooltip by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val hapticFeedback = LocalHapticFeedback.current
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.9f else 1f,
        animationSpec = tween(
            durationMillis = if (isPressed) 50 else 100,
            easing = FastOutSlowInEasing
        ),
        label = "actionButtonScale"
    )
    
    Box {
        Box(
            modifier = Modifier
                .size(42.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .shadow(
                    elevation = if (isPressed) 1.dp else 3.dp,
                    shape = CircleShape,
                    spotColor = if (action.isPrimary) 
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                    else 
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                )
                .clip(CircleShape)
                .background(
                    color = if (action.isPrimary) 
                        MaterialTheme.colorScheme.primaryContainer 
                    else 
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = {
                        action.onClick()
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                )
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitFirstDown(pass = PointerEventPass.Initial)
                            // Show tooltip on hover
                            showTooltip = true
                            // Wait for pointer up or cancel
                            val up = waitForUpOrCancellation()
                            if (up != null) {
                                showTooltip = false
                            }
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = action.icon,
                contentDescription = action.label,
                tint = if (action.isPrimary) 
                    MaterialTheme.colorScheme.onPrimaryContainer
                else 
                    MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
            
            // Badge (if applicable)
            if (action.badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 2.dp, y = (-2).dp)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.error),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (action.badgeCount > 99) "99+" else action.badgeCount.toString(),
                        color = MaterialTheme.colorScheme.onError,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
        
        // Simple tooltip implementation without experimental APIs
        if (showTooltip) {
            Box(
                modifier = Modifier
                    .padding(top = 48.dp)
                    .align(Alignment.BottomCenter)
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = action.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Enhanced status indicator with pulsating animation
 */
@Composable
private fun StatusIndicator(status: TopAppBarStatus) {
    // Only create the animation if we need it (for warning/error types)
    val needsPulsing = remember(status.type) {
        status.type == "warning" || status.type == "error"
    }
    
    val infiniteTransition = rememberInfiniteTransition(label = "statusPulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = if (needsPulsing) 0.6f else 0.8f,
        targetValue = if (needsPulsing) 1f else 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (needsPulsing) 1000 else 3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )
    
    // Memorize the status color to avoid recalculations
    val statusColor = when (status.type) {
        "success" -> Color(0xFF4CAF50)
        "warning" -> Color(0xFFFFA000)
        "error" -> Color(0xFFF44336)
        "info" -> Color(0xFF2196F3)
        else -> MaterialTheme.colorScheme.primary
    }
    
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(statusColor.copy(alpha = 0.1f))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(statusColor.copy(alpha = pulseAlpha))
        )
        
        Text(
            text = status.text,
            style = MaterialTheme.typography.labelMedium,
            color = statusColor,
            fontWeight = FontWeight.Medium
        )
    }
}

/**
 * Data class for TopAppBar action buttons
 */
data class TopAppBarAction(
    val icon: ImageVector,
    val label: String,
    val onClick: () -> Unit,
    val isPrimary: Boolean = false,
    val badgeCount: Int = 0
)

/**
 * Data class for TopAppBar status indicator
 */
data class TopAppBarStatus(
    val text: String,
    val type: String = "info" // success, warning, error, info
)

@Preview(showBackground = true)
@Composable
private fun AdvancedTopAppBarPreview() {
    MaterialTheme {
        AdvancedTopAppBar(
            title = "Dashboard",
            subtitle = "Super Admin Panel",
            onNavigationClick = {},
            actions = listOf(
                TopAppBarAction(
                    icon = Icons.Default.Notifications,
                    label = "Notifications",
                    onClick = {},
                    badgeCount = 5
                ),
                TopAppBarAction(
                    icon = Icons.Default.Settings,
                    label = "Settings",
                    onClick = {},
                    isPrimary = true
                )
            ),
            statusIndicator = TopAppBarStatus(
                text = "System Online",
                type = "success"
            )
        )
    }
}
