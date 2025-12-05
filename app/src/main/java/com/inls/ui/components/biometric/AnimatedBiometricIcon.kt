package com.inls.ui.components.biometric

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.foundation.layout.Column
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.inls.ui.theme.INLSTheme

/**
 * Animated biometric icon that changes based on the current state.
 *
 * The icon will scale up and down based on the state, and the background color will change based on
 * the type of biometric authentication.
 *
 * @param biometricState The current state of the biometric authentication.
 * @param modifier Modifier to be applied to the icon container.
 */
@Composable
fun AnimatedBiometricIcon(
    biometricState: BiometricState,
    modifier: Modifier = Modifier
) {
    val transition = updateTransition(targetState = biometricState, label = "biometricIcon")
    
    // Scale animation
    val scale by transition.animateFloat(
        transitionSpec = { tween(durationMillis = 300, easing = FastOutSlowInEasing) },
        label = "scale"
    ) { state ->
        when (state) {
            BiometricState.SUCCESS -> 1.1f
            else -> 1f
        }
    }
    
    // Rotation animation for fingerprint
    val infiniteTransition = rememberInfiniteTransition()
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )
    
    // Background color animation
    val backgroundColor by transition.animateColor(
        label = "backgroundColor"
    ) { state ->
        when (state) {
            BiometricState.FINGERPRINT -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
            BiometricState.FACE -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.2f)
            BiometricState.SUCCESS -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.2f)
            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
        }
    }
    
    // Icon based on state
    val (icon, iconTint) = when (biometricState) {
        BiometricState.FINGERPRINT -> Icons.Default.Fingerprint to MaterialTheme.colorScheme.primary
        BiometricState.FACE -> Icons.Default.Face to MaterialTheme.colorScheme.secondary
        BiometricState.SUCCESS -> Icons.Default.Fingerprint to MaterialTheme.colorScheme.tertiary
        else -> Icons.Default.Fingerprint to MaterialTheme.colorScheme.onSurfaceVariant
    }
    
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(150.dp)
            .clip(CircleShape)
            .background(backgroundColor)
            .scale(scale)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = when (biometricState) {
                BiometricState.FINGERPRINT -> "Fingerprint Icon"
                BiometricState.FACE -> "Face Recognition Icon"
                BiometricState.SUCCESS -> "Success Icon"
                else -> "Biometric Icon"
            },
            tint = iconTint,
            modifier = Modifier
                .fillMaxSize(0.6f)
                .rotate(if (biometricState == BiometricState.FINGERPRINT) rotation else 0f)
        )
    }
}

/**
 * Preview for the `AnimatedBiometricIcon` composable with different biometric states.
 *
 * This function showcases the `AnimatedBiometricIcon` in various states including IDLE, FINGERPRINT,
 * FACE, and SUCCESS within the `INLSTheme`. Useful for visual verification during development.
 */
@Preview(showBackground = true)
@Composable
private fun AnimatedBiometricIconPreview() {
    INLSTheme {
        Column {
            AnimatedBiometricIcon(biometricState = BiometricState.IDLE)
            AnimatedBiometricIcon(biometricState = BiometricState.FINGERPRINT)
            AnimatedBiometricIcon(biometricState = BiometricState.FACE)
            AnimatedBiometricIcon(biometricState = BiometricState.SUCCESS)
        }
    }
}
