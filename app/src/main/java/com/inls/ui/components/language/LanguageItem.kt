package com.inls.ui.components.language

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * A composable function that represents a single item in the language selection list.
 *
 * @param language The language to display in this item.
 * @param isSelected Boolean value indicating whether this language is currently selected.
 * @param onSelect Callback function invoked when the language item is selected.
 * @param modifier Modifier to be applied to the item.
 *
 * This function displays the language name and code, and visually indicates selection state
 * through animated background color, border, and elevation changes. When selected, a check icon
 * appears beside the language name.
 *
 * The following animation specs are used:
 * - For elevation and border width, a 300ms tween animation is used.
 * - For background color, a 300ms tween animation is used.
 *
 * The component's elevation, border width, and background color are all animated based on the
 * value of `isSelected`. The component is also clickable, and will invoke `onSelect` when
 * clicked.
 */
@Composable
fun LanguageItem(
    language: Language,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Animation specs
    val dpTweenSpec = tween<Dp>(durationMillis = 200)
    val colorTweenSpec = tween<Color>(durationMillis = 200)
    
    val animatedElevation by animateDpAsState(
        targetValue = if (isSelected) 0.dp else 1.dp,
        animationSpec = dpTweenSpec,
        label = "elevationAnimation"
    )

    val animatedBorderWidth by animateDpAsState(
        targetValue = if (isSelected) 2.dp else 0.dp,
        animationSpec = dpTweenSpec,
        label = "borderAnimation"
    )

    val animatedBackgroundColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        animationSpec = colorTweenSpec,
        label = "backgroundColorAnimation"
    )
    
    val animatedContentColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = colorTweenSpec,
        label = "contentColorAnimation"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = if (isSelected) 1.dp else 0.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = if (isSelected) 1f else 0.4f),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onSelect() },
        elevation = CardDefaults.cardElevation(
            defaultElevation = animatedElevation,
            pressedElevation = 2.dp,
            focusedElevation = 4.dp,
            hoveredElevation = 3.dp,
            draggedElevation = 1.dp,
            disabledElevation = 0.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = animatedBackgroundColor
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Language info
            Column {
                Text(
                    text = language.getDisplayName(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    color = animatedContentColor
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = language.getDisplayCode(),
                    style = MaterialTheme.typography.bodySmall,
                    color = animatedContentColor.copy(alpha = 0.8f)
                )
            }

            // Selection indicator
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Selected",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

/**
 * Preview for [LanguageItem], showing both selected and unselected states.
 */
@Preview
@Composable
private fun LanguageItemPreview() {
    MaterialTheme {
        Column {
            LanguageItem(
                language = Language("English", "en"),
                isSelected = true,
                onSelect = {}
            )

            Spacer(modifier = Modifier.height(8.dp))

            LanguageItem(
                language = Language("हिन्दी (Hindi)", "hi"),
                isSelected = false,
                onSelect = {}
            )
        }
    }
}
