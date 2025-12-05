package com.inls.ui.components.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * AnimatedDataCard is an enhanced version of a dashboard metric card with animations.
 * It displays a metric with its title, value, and an optional icon.
 * The card animates when the value changes and can expand to show additional details.
 *
 * @param title The title of the metric
 * @param value The current value of the metric as a string
 * @param icon Optional icon to display with the metric
 * @param gradientColors List of colors to use for the gradient background
 * @param detailContent Optional composable content to show when the card is expanded
 * @param onClick Optional callback when the card is clicked
 * @param modifier Modifier for the card
 */
@Suppress("ModifierParameter")
@Composable
fun AnimatedDataCard(
    title: String,
    value: String,
    icon: ImageVector? = null,
    gradientColors: List<Color>,
    detailContent: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    var previousValue by remember { mutableStateOf("") }
    var animatedValue by remember { mutableStateOf(value) }

    // Animation for value changes
    val transition = updateTransition(targetState = value, label = "valueTransition")

    // Animate the scale when value changes
    val scale by transition.animateFloat(
        transitionSpec = {
            if (targetState != previousValue) {
                keyframes {
                    durationMillis = 500
                    1.0f at 0
                    1.2f at 100
                    1.0f at 500
                }
            } else {
                snap()
            }
        },
        label = "scaleAnimation"
    ) { 1.0f }

    // For numeric animation
    val animatable = remember { Animatable(0f) }

    // Update animation target when value changes
    LaunchedEffect(value) {
        previousValue = value

        // Simulate counting animation for numeric values
        if (value.all { it.isDigit() || it == '.' || it == ',' }) {
            try {
                val numericValue = value.filter { it.isDigit() }.toInt()
                val startValue = previousValue.filter { it.isDigit() }.toIntOrNull() ?: 0

                // Animate from start to target value
                animatable.snapTo(startValue.toFloat())
                animatable.animateTo(
                    targetValue = numericValue.toFloat(),
                    animationSpec = tween(500, easing = FastOutSlowInEasing)
                )
            } catch (_: Exception) {
                // Fallback to direct value if parsing fails
                animatedValue = value
            }
        } else {
            animatedValue = value
        }
    }

    // Update the animated value whenever the animatable changes
    animatedValue = if (value.all { it.isDigit() || it == '.' || it == ',' }) {
        try {
            animatable.value.toInt().toString()
        } catch (_: Exception) {
            value
        }
    } else {
        value
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(16.dp),
                spotColor = gradientColors.first().copy(alpha = 0.5f)
            )
            .clickable {
                if (detailContent != null) {
                    expanded = !expanded
                }
                onClick?.invoke()
            },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column {
            // Main card content
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.linearGradient(gradientColors)
                    )
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Title and icon
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (icon != null) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }

                        // Expand/collapse icon if detail content exists
                        if (detailContent != null) {
                            Icon(
                                imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = if (expanded) "Collapse" else "Expand",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Animated value
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = animatedValue,
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.scale(scale)
                        )
                    }
                }
            }

            // Expandable detail section
            if (detailContent != null) {
                AnimatedVisibility(
                    visible = expanded,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(16.dp)
                    ) {
                        detailContent()
                    }
                }
            }
        }
    }
}
