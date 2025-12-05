package com.inls.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * A composable that applies the app's standard gradient background.
 * 
 * @param modifier Optional modifier to be applied to the background
 * @param contentAlignment Alignment of the content within the background
 * @param content The composable content to be displayed on top of the gradient background
 */
@Composable
fun GradientBackground(
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Teal300,
                        Teal500,
                        Teal700
                    )
                )
            ),
        contentAlignment = contentAlignment,
        content = content
    )
}

/**
 * A surface that applies the app's gradient background with optional elevation and padding.
 * 
 * @param modifier Optional modifier to be applied to the surface
 * @param content The composable content to be displayed on the surface
 */
@Composable
fun GradientSurface(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = Color.Transparent
    ) {
        GradientBackground(modifier = Modifier.fillMaxSize()) {
            content()
        }
    }
}
