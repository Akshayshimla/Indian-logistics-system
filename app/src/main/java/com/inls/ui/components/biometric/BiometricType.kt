package com.inls.ui.components.biometric

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Data class representing a biometric authentication type
 *
 * @property title Display name of the biometric type
 * @property icon Icon to represent the biometric type
 * @property description Description text for the biometric type
 * @property state The corresponding BiometricState
 */
data class BiometricType(
    val title: String,
    val icon: ImageVector,
    val description: String,
    val state: BiometricState
)

/**
 * Enum representing the different states of biometric authentication
 */
enum class BiometricState {
    IDLE,
    FINGERPRINT,
    FACE,
    SUCCESS
}

/**
 * List of supported biometric types with their respective configurations
 */
val defaultBiometricTypes = listOf(
    BiometricType(
        title = "Fingerprint",
        icon = Icons.Default.Fingerprint,
        description = "Quickly unlock with your fingerprint",
        state = BiometricState.FINGERPRINT
    ),
    BiometricType(
        title = "Face Recognition",
        icon = Icons.Default.Face,
        description = "Securely authenticate with your face",
        state = BiometricState.FACE
    )
)
