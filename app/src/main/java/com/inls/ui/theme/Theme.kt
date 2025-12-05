package com.inls.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Teal300,
    secondary = Teal500,
    tertiary = Teal700,
    background = Color.Black,
    surface = Color.Black,
    onPrimary = Color.Black,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White,
    primaryContainer = Teal700,
    onPrimaryContainer = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = Teal500,
    secondary = Teal700,
    tertiary = Teal300,
    background = Teal50,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.Black,
    onBackground = Color.Black,
    onSurface = Color.Black,
    primaryContainer = Teal100,
    onPrimaryContainer = Teal700
)

/**
 * A composable that applies a custom [MaterialTheme] to its content, configured for the
 * INLS app's design. The theme is determined by the [darkTheme] parameter, which is
 * `true` if the system is in dark theme mode, and `false` otherwise.
 *
 * If [dynamicColor] is `true`, the theme will use dynamic colors on Android 12+.
 *
 * @param darkTheme whether to use the dark theme
 * @param dynamicColor whether to use dynamic colors on Android 12+
 * @param content the content to be themed
 */
@Composable
fun INLSTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = {
            // Apply custom spacing values
            MaterialTheme(
                colorScheme = colorScheme,
                typography = Typography,
                shapes = MaterialTheme.shapes,
                content = content
            )
        }
    )
}