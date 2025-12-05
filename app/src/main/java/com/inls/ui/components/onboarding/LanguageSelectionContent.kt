package com.inls.ui.components.onboarding

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * A composable that displays a list of language options for selection.
 *
 * This component shows a list of available languages with visual feedback for the selected language.
 * Each language is displayed in an elevated card with a selection indicator.
 *
 * @param onLanguageSelected Callback when a language is selected
 * @param modifier Modifier to be applied to the component
 */
@Composable
fun LanguageSelectionContent(
    onLanguageSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val languages = listOf("English", "हिंदी (Hindi)", "தமிழ் (Tamil)", "मराठी (Marathi)", "ಕನ್ನಡ (Kannada)")
    var selectedLanguage by remember { mutableStateOf(languages.first()) }
    
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
    ) {
        languages.forEachIndexed { index, language ->
            val isSelected = language == selectedLanguage
            
            // Add staggered animation delay based on index
            val animDelay = 50 * index
            
            // Enhanced language selection card with animation
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { 
                        selectedLanguage = language
                        onLanguageSelected(language)
                    }
                    .graphicsLayer {
                        // Add subtle animation based on selection state
                        translationY = if (isSelected) -2f else 0f
                    },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = if (isSelected) 
                        MaterialTheme.colorScheme.primaryContainer 
                    else 
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                ),
                elevation = CardDefaults.elevatedCardElevation(
                    defaultElevation = if (isSelected) 6.dp else 2.dp
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Language flag or icon could be added here
                    
                    Text(
                        text = language,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.weight(1f)
                    )
                    
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Selected",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
