package com.inls.ui.components.login.common

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/**
 * A customizable segmented control component that allows selection between multiple text options.
 *
 * @param items List of text items to display as segments
 * @param selectedItem Currently selected item from the items list
 * @param onItemSelected Callback when an item is selected, returns the selected item text
 * @param modifier Modifier to be applied to the component
 * @param cornerRadius Corner radius of the segmented control and its segments
 * @param selectedColor Background color of the selected segment
 * @param unselectedColor Background color of the unselected segments and container
 * @param selectedTextColor Text color of the selected segment
 * @param unselectedTextColor Text color of the unselected segments
 */
@Composable
fun SegmentedTextControl(
    items: List<String>,
    selectedItem: String,
    onItemSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Int = 24,
    selectedColor: Color = MaterialTheme.colorScheme.primary,
    unselectedColor: Color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
    selectedTextColor: Color = MaterialTheme.colorScheme.onPrimary,
    unselectedTextColor: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Surface(
        color = unselectedColor,
        shape = RoundedCornerShape(cornerRadius.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .padding(4.dp)
                .fillMaxWidth()
        ) {
            items.forEach { item ->
                val isSelected = item == selectedItem
                
                // Animate background color
                val backgroundColor by animateColorAsState(
                    targetValue = if (isSelected) selectedColor else Color.Transparent,
                    label = "backgroundColor"
                )
                
                // Animate text color
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) selectedTextColor else unselectedTextColor,
                    label = "textColor"
                )
                
                // Calculate corner radius for segments
                val cornerRadiusPx = (cornerRadius - 4).coerceAtLeast(0).dp
                
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(cornerRadiusPx))
                        .background(backgroundColor)
                        .clickable { onItemSelected(item) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item,
                        color = textColor,
                        style = MaterialTheme.typography.labelLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun SegmentedTextControlPreview() {
    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SegmentedTextControl(
                items = listOf("Email", "Phone"),
                selectedItem = "Email",
                onItemSelected = {}
            )
            
            SegmentedTextControl(
                items = listOf("Option 1", "Option 2", "Option 3"),
                selectedItem = "Option 2",
                onItemSelected = {}
            )
        }
    }
}