package com.inls.ui.components.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * A column definition for the InteractiveDataTable.
 *
 * @param title The header title for the column
 * @param weight The width weight of the column relative to other columns
 * @param contentAlignment The alignment of content within the column
 * @param sortable Whether the column is sortable
 * @param content A composable function that renders the cell content for a given data item
 */
data class ColumnDefinition<T>(
    val title: String,
    val weight: Float = 1f,
    val contentAlignment: Alignment = Alignment.CenterStart,
    val sortable: Boolean = false,
    val content: @Composable (T) -> Unit
)

/**
 * Sort direction for table columns.
 */
enum class SortDirection {
    NONE, ASCENDING, DESCENDING
}

/**
 * InteractiveDataTable is an advanced table component with sorting, filtering, and expandable rows.
 *
 * @param items The list of data items to display in the table
 * @param columns The column definitions for the table
 * @param modifier Modifier for the table
 * @param initialSortColumn The initial column to sort by (null for no initial sorting)
 * @param initialSortDirection The initial sort direction
 * @param onSort Callback when sorting is changed, receives column index and sort direction
 * @param rowBackgroundColor Function to determine the background color of each row
 * @param expandableContent Optional function to provide expandable content for each row
 * @param onRowClick Optional callback when a row is clicked
 * @param emptyContent Content to display when the items list is empty
 */
@Composable
fun <T> InteractiveDataTable(
    items: List<T>,
    columns: List<ColumnDefinition<T>>,
    modifier: Modifier = Modifier,
    initialSortColumn: Int? = null,
    initialSortDirection: SortDirection = SortDirection.NONE,
    onSort: ((Int, SortDirection) -> Unit)? = null,
    rowBackgroundColor: @Composable (index: Int, isExpanded: Boolean) -> Color = { index, isExpanded ->
        if (isExpanded) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
        } else if (index % 2 == 0) {
            MaterialTheme.colorScheme.surface
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        }
    },
    expandableContent: (@Composable (T) -> Unit)? = null,
    onRowClick: ((T) -> Unit)? = null,
    emptyContent: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No data available",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
) {
    var sortColumnIndex by remember { mutableStateOf(initialSortColumn) }
    var sortDirection by remember { mutableStateOf(initialSortDirection) }
    val listState = rememberLazyListState()
    
    // Track expanded rows
    val expandedRows = remember { mutableStateMapOf<Int, Boolean>() }
    
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Table header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(vertical = 12.dp, horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                columns.forEachIndexed { index, column ->
                    Box(
                        modifier = Modifier
                            .weight(column.weight)
                            .let {
                                if (column.sortable) {
                                    it.clickable {
                                        val newDirection = when {
                                            sortColumnIndex != index -> SortDirection.ASCENDING
                                            sortDirection == SortDirection.ASCENDING -> SortDirection.DESCENDING
                                            else -> SortDirection.ASCENDING
                                        }
                                        sortColumnIndex = index
                                        sortDirection = newDirection
                                        onSort?.invoke(index, newDirection)
                                    }
                                } else {
                                    it
                                }
                            },
                        contentAlignment = column.contentAlignment
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = column.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            
                            if (column.sortable) {
                                val iconRotation by animateFloatAsState(
                                    targetValue = when {
                                        sortColumnIndex != index -> 0f
                                        sortDirection == SortDirection.ASCENDING -> 0f
                                        else -> 180f
                                    },
                                    animationSpec = tween(200),
                                    label = "sortIconRotation"
                                )
                                
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Sort",
                                    modifier = Modifier
                                        .size(20.dp)
                                        .rotate(iconRotation)
                                        .alpha(if (sortColumnIndex == index) 1f else 0.3f),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                
                // Add extra column for expand button if expandable content exists
                if (expandableContent != null) {
                    Box(
                        modifier = Modifier.width(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Empty header for expand column
                    }
                }
            }
            
            Divider()
            
            if (items.isEmpty()) {
                emptyContent()
            } else {
                // Table body
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(items.toList()) { item ->
                        val index = items.indexOf(item)
                        val isExpanded = expandedRows[index] == true
                        
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(rowBackgroundColor(index, isExpanded))
                                .clickable(enabled = onRowClick != null) {
                                    onRowClick?.invoke(item)
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp, horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                columns.forEach { column ->
                                    Box(
                                        modifier = Modifier.weight(column.weight),
                                        contentAlignment = column.contentAlignment
                                    ) {
                                        column.content(item)
                                    }
                                }
                                
                                // Add expand button if expandable content exists
                                if (expandableContent != null) {
                                    IconButton(
                                        onClick = {
                                            expandedRows[index] = !isExpanded
                                        },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isExpanded) {
                                                Icons.Default.KeyboardArrowUp
                                            } else {
                                                Icons.Default.KeyboardArrowDown
                                            },
                                            contentDescription = if (isExpanded) {
                                                "Collapse"
                                            } else {
                                                "Expand"
                                            },
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                            
                            // Expandable content
                            if (expandableContent != null) {
                                AnimatedVisibility(
                                    visible = isExpanded,
                                    enter = fadeIn() + expandVertically(),
                                    exit = fadeOut() + shrinkVertically()
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 8.dp)
                                    ) {
                                        expandableContent(item)
                                    }
                                }
                            }
                            
                            Divider()
                        }
                    }
                }
            }
        }
    }
}

/**
 * Helper extension function to set the alpha of a Modifier conditionally.
 */
private fun Modifier.alpha(alpha: Float): Modifier {
    return this.then(Modifier.graphicsLayer(alpha = alpha))
}
