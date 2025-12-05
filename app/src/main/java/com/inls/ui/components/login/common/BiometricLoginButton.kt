package com.inls.ui.components.login.common

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.inls.ui.theme.INLSTheme

/**
 * A button component for biometric authentication.
 *
 * @param onClick Callback when the button is clicked
 * @param modifier Modifier to be applied to the component
 * @param text Text to display on the button
 * @param enabled Whether the button is enabled
 */
@Composable
fun BiometricLoginButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String = "Use Biometric Login",
    enabled: Boolean = true
) {
    TextButton(
        onClick = onClick,
        modifier = modifier.padding(top = 8.dp),
        colors = ButtonDefaults.textButtonColors(
            contentColor = MaterialTheme.colorScheme.primary
        ),
        enabled = enabled
    ) {
        Icon(
            imageVector = Icons.Default.Face,
            contentDescription = "Biometric Authentication",
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

/**
 * Preview of the BiometricLoginButton component.
 */
@Preview(showBackground = true)
@Composable
fun BiometricLoginButtonPreview() {
    INLSTheme {
        BiometricLoginButton(
            onClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

/**
 * Preview of the BiometricLoginButton component in disabled state.
 */
@Preview(showBackground = true)
@Composable
fun BiometricLoginButtonDisabledPreview() {
    INLSTheme {
        BiometricLoginButton(
            onClick = {},
            enabled = false,
            modifier = Modifier.padding(16.dp)
        )
    }
}
