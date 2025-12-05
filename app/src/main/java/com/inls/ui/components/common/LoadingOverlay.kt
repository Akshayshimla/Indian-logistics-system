package com.inls.ui.components.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * A full-screen overlay that shows a loading indicator.
 * This is typically used to indicate that a background operation is in progress.
 *
 * @param modifier Modifier to be applied to the overlay container
 * @param backgroundColor The background color of the overlay (semi-transparent black by default)
 * @param indicatorColor The color of the loading indicator
 */
@Composable
fun LoadingOverlay(
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color.Black.copy(alpha = 0.5f),
    indicatorColor: Color = Color.White
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            color = indicatorColor,
            strokeWidth = 3.dp
        )
    }
}
