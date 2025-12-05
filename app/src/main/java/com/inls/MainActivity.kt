package com.inls

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import com.inls.ui.navigation.NavGraph
import com.inls.ui.theme.INLSTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Main entry point for the application.
 */
@AndroidEntryPoint
class MainActivity : FragmentActivity() {
    /**
     * This is the main entry point of the application. It sets up the Compose
     * UI and the navigation system.
     *
     * @param savedInstanceState The saved instance state of the activity.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            INLSTheme {
                // A surface container using the 'background' color from the theme
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    NavGraph()
                }
            }
        }
    }
}