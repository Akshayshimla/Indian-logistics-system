package com.inls.ui.components.login.common

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.inls.R
import com.inls.ui.theme.INLSTheme

/**
 * A composable that displays the login header with app logo and welcome text.
 *
 * @param title The main title text to display
 * @param modifier Modifier to be applied to the component
 */
@SuppressLint("ModifierParameter")
@Composable
fun LoginHeader(
    title: String = "Welcome Back!",
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier.fillMaxWidth()
    ) {
        // Logo with gradient background
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(MaterialTheme.shapes.medium)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                )
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "App Logo",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }
        
        // Title text
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Preview of the LoginHeader component.
 */
@Preview(showBackground = true)
@Composable
fun LoginHeaderPreview() {
    INLSTheme {
        LoginHeader(
            modifier = Modifier.padding(16.dp)
        )
    }
}

/**
 * Preview of the LoginHeader component with custom text.
 */
@Preview(showBackground = true)
@Composable
fun LoginHeaderCustomTextPreview() {
    INLSTheme {
        LoginHeader(
            title = "Hello There!",
            modifier = Modifier.padding(16.dp)
        )
    }
}