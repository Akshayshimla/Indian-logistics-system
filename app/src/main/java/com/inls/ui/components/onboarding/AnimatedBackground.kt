package com.inls.ui.components.onboarding

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.*
import kotlin.random.Random

/**
 * A composable that displays an animated gradient background with floating elements.
 *
 * This component creates a visually appealing background with a gradient,
 * animated floating orbs, and particle effects that respond to user interaction.
 *
 * @param gradientColors The colors to use for the gradient background
 * @param modifier Modifier to be applied to the component
 * @param particleCount Number of particles to render (default: 30)
 * @param useParticles Whether to show the floating particles (default: true)
 */
@Composable
fun AnimatedBackground(
    gradientColors: List<Color>,
    modifier: Modifier = Modifier,
    particleCount: Int = 30,
    useParticles: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition(label = "backgroundAnimation")

    // Orb animations
    val orb1Position by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(25000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb1"
    )

    val orb2Position by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(35000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb2"
    )

    val orb3Position by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(40000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb3"
    )

    // Pulsing effect for orbs
    val pulse1 by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse1"
    )

    val pulse2 by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse2"
    )

    // Generate particles with random properties
    val particles = remember(particleCount) {
        List(particleCount) {
            Particle(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                size = Random.nextFloat() * 4 + 2,
                speed = Random.nextFloat() * 0.5f + 0.1f,
                alpha = Random.nextFloat() * 0.3f + 0.1f,
                angle = Random.nextFloat() * 360f
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                // Create a gradient brush that covers the entire area
                val gradient = Brush.verticalGradient(
                    colors = gradientColors,
                    startY = 0f,
                    endY = size.height
                )
                onDrawWithContent {
                    drawRect(brush = gradient)
                    drawContent()
                }
            }
    ) {
        // Main orbs with blur and glow effects - Increased alpha and size for better visibility
        Orb(
            color = MaterialTheme.colorScheme.primary,
            size = 400.dp, // Increased size
            position = orb1Position,
            orbitRadius = 150f, // Increased orbit radius
            orbitYOffset = 80f, // Increased Y offset
            scale = pulse1,
            alpha = 0.2f, // Increased alpha
            blurRadius = 120.dp // Increased blur
        )

        Orb(
            color = MaterialTheme.colorScheme.secondary,
            size = 350.dp, // Increased size
            position = orb2Position,
            orbitRadius = -180f, // Increased orbit radius
            orbitYOffset = 120f, // Increased Y offset
            yOffset = 200f,
            scale = pulse2,
            alpha = 0.15f, // Increased alpha
            blurRadius = 100.dp // Increased blur
        )

        Orb(
            color = MaterialTheme.colorScheme.tertiary,
            size = 250.dp, // Increased size
            position = orb3Position,
            orbitRadius = 120f, // Increased orbit radius
            orbitYOffset = -150f, // Increased Y offset
            yOffset = 400f,
            scale = pulse1 * 0.8f,
            alpha = 0.12f, // Increased alpha
            blurRadius = 80.dp // Increased blur
        )

        // Floating particles - enhanced for better visibility
        if (useParticles) {
            val particleColor = MaterialTheme.colorScheme.onBackground
            val highlightColor = MaterialTheme.colorScheme.primary

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = 0.8f }
            ) {
                val time = System.currentTimeMillis() / 1000f

                particles.forEachIndexed { index, particle ->
                    val x = (particle.x * size.width) + (cos(particle.angle + time * particle.speed) * 30f)
                    val y = (particle.y * size.height) + (sin(particle.angle + time * particle.speed) * 30f)

                    // Draw glow/aura for some particles
                    if (index % 5 == 0) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    highlightColor.copy(alpha = particle.alpha * 0.5f),
                                    highlightColor.copy(alpha = 0f)
                                ),
                                radius = particle.size * 3,
                                center = Offset(x, y)
                            ),
                            radius = particle.size * 3,
                            center = Offset(x, y),
                            blendMode = BlendMode.Plus
                        )
                    }

                    // Draw the main particle
                    drawCircle(
                        color = if (index % 3 == 0) highlightColor else particleColor,
                        radius = if (index % 3 == 0) particle.size * 1.5f else particle.size,
                        center = Offset(x, y),
                        blendMode = BlendMode.SrcOver
                    )
                }
            }
        }
    }
}

/**
 * A single particle in the background animation.
 */
private data class Particle(
    val x: Float,
    val y: Float,
    val size: Float,
    val speed: Float,
    val alpha: Float,
    val angle: Float
)

/**
 * A single orb in the background animation.
 */
@Composable
private fun Orb(
    color: Color,
    size: Dp,
    position: Float,
    orbitRadius: Float,
    orbitYOffset: Float = 0f,
    yOffset: Float = 0f,
    scale: Float = 1f,
    alpha: Float = 0.1f,
    blurRadius: Dp = 80.dp
) {
    val radians = Math.toRadians(position.toDouble())

    Box(
        modifier = Modifier
            .size(size * scale)
            .offset(
                x = (cos(radians) * orbitRadius).dp,
                y = (sin(radians) * orbitYOffset).dp + yOffset.dp
            )
            .blur(blurRadius, BlurredEdgeTreatment(RectangleShape))
            .graphicsLayer { this.alpha = alpha }
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        color,
                        color.copy(alpha = 0f)
                    ),
                    radius = size.value * 0.8f,
                    center = Offset.Zero
                ),
                shape = CircleShape
            )
    )
}

/**
 * Custom easing for smoother animations.
 */
private val EaseInOutCubic: Easing = object : Easing {
    override fun transform(fraction: Float): Float {
        return if (fraction < 0.5f) {
            4f * fraction * fraction * fraction
        } else {
            1f - (-2f * fraction + 2f).pow(3) / 2f
        }
    }
}