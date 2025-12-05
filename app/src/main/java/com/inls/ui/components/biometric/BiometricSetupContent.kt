package com.inls.ui.components.biometric

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inls.ui.theme.INLSTheme

/**
 * Composable for the biometric setup screen content
 *
 * @param selectedBiometricType Selected biometric type or null if none selected
 * @param isProcessing Whether the screen is in a processing state
 * @param availableBiometricTypes List of available biometric types
 * @param onBiometricTypeSelected Callback when a biometric type is selected
 * @param onSkip Callback when skip is clicked
 * @param modifier Modifier to be applied to the content
 */

@SuppressLint("ModifierParameter")
@Composable
fun BiometricSetupContent(
    selectedBiometricType: BiometricState? = null,
    isProcessing: Boolean = false,
    availableBiometricTypes: List<BiometricType> = emptyList(),
    onBiometricTypeSelected: (BiometricState) -> Unit = {},
    onSkip: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Background gradient based on selected biometric type
    val backgroundGradient = when (selectedBiometricType) {
        BiometricState.FINGERPRINT -> Brush.verticalGradient(
            colors = listOf(
                MaterialTheme.colorScheme.primaryContainer,
                MaterialTheme.colorScheme.surface
            )
        )
        BiometricState.FACE -> Brush.verticalGradient(
            colors = listOf(
                MaterialTheme.colorScheme.secondaryContainer,
                MaterialTheme.colorScheme.surface
            )
        )
        else -> Brush.verticalGradient(
            colors = listOf(
                MaterialTheme.colorScheme.surface,
                MaterialTheme.colorScheme.surfaceVariant
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundGradient)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Animated biometric icon
            AnimatedBiometricIcon(
                biometricState = selectedBiometricType ?: BiometricState.IDLE,
                modifier = Modifier
                    .size(150.dp)
                    .padding(vertical = 16.dp)
            )

            // Title
            Text(
                text = when (selectedBiometricType) {
                    BiometricState.FINGERPRINT -> "Fingerprint Authentication"
                    BiometricState.FACE -> "Face Recognition"
                    BiometricState.SUCCESS -> "All Set!"
                    else -> "Secure Your Account"
                },
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    lineHeight = 36.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )

            // Description
            Text(
                text = when (selectedBiometricType) {
                    BiometricState.FINGERPRINT -> "Place your finger on the sensor to verify your identity"
                    BiometricState.FACE -> "Position your face in the frame to complete setup"
                    BiometricState.SUCCESS -> "You can now use biometrics to quickly and securely access your account"
                    else -> "Add an extra layer of security to your account with biometric authentication"
                },
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Show biometric options or setup status
            when {
                // Show loading state
                isProcessing -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp),
                            strokeWidth = 3.dp
                        )
                    }
                }

                // Show success state
                selectedBiometricType == BiometricState.SUCCESS -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Text(
                            text = "Biometric authentication is now set up!",
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = 24.dp)
                        )

//                        Button(
//                            onClick = onSkip,
//                            modifier = Modifier.fillMaxWidth(0.8f)
//                        ) {
//                            Text("Continue")
//                        }
                    }
                }

                // Show biometric options
                else -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        availableBiometricTypes.forEach { type ->
                            BiometricOptionItem(
                                type = type,
                                isSelected = selectedBiometricType == type.state,
                                onClick = { onBiometricTypeSelected(type.state) }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Skip button
                        TextButton(
                            onClick = onSkip,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                "Skip for now",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Preview for [BiometricSetupContent].
 *
 * Displays a preview of [BiometricSetupContent] with all biometric types available and no type selected.
 *
 * The preview is shown with a background and system UI.
 */
@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun BiometricSetupContentPreview() {
    INLSTheme {
        Surface {
            BiometricSetupContent(
                selectedBiometricType = null,
                availableBiometricTypes = defaultBiometricTypes,
                onBiometricTypeSelected = {},
                onSkip = {}
            )
        }
    }
}
