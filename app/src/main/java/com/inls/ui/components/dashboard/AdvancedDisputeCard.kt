package com.inls.ui.components.dashboard

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

/**
 * Advanced Dispute Card component for displaying dispute information in a professional layout.
 * 
 * @param disputeId Dispute identifier
 * @param title Dispute title or summary
 * @param description Detailed description of the dispute
 * @param status Current status of the dispute (open, in_progress, resolved)
 * @param priority Priority level of the dispute (high, medium, low)
 * @param category Category of the dispute (payment, service, etc.)
 * @param raisedBy Name of the person who raised the dispute
 * @param raisedByRole Role of the person who raised the dispute (customer, driver)
 * @param createdDate Date when the dispute was created
 * @param lastUpdatedDate Date when the dispute was last updated
 * @param assignedTo Name of the person assigned to handle the dispute
 * @param onClick Callback when the card is clicked
 * @param onViewDetails Callback when the view details action is clicked
 * @param onAssign Callback when the assign action is clicked
 * @param onResolve Callback when the resolve action is clicked
 * @param onEscalate Callback when the escalate action is clicked
 * @param modifier Modifier for the component
 */
@Composable
fun AdvancedDisputeCard(
    disputeId: String,
    title: String,
    description: String,
    status: String,
    priority: String,
    category: String,
    raisedBy: String,
    raisedByRole: String,
    createdDate: Long,
    lastUpdatedDate: Long,
    assignedTo: String? = null,
    onClick: () -> Unit,
    onViewDetails: () -> Unit,
    onAssign: (() -> Unit)? = null,
    onResolve: (() -> Unit)? = null,
    onEscalate: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    
    // Define colors based on status and priority - memoize to avoid recalculations
    val statusColor = remember(status) {
        when (status.lowercase()) {
            "open" -> Color(0xFFF44336)  // Red
            "in_progress" -> Color(0xFFFFA000)  // Amber
            "resolved" -> Color(0xFF4CAF50)  // Green
            else -> Color.Gray
        }
    }
    
    val priorityColor = remember(priority) {
        when (priority.lowercase()) {
            "high" -> Color(0xFFF44336)  // Red
            "medium" -> Color(0xFFFFA000)  // Amber
            "low" -> Color(0xFF4CAF50)  // Green
            else -> Color.Gray
        }
    }
    
    // Use spring animation for smoother, more natural elevation changes
    val cardElevation by animateFloatAsState(
        targetValue = if (expanded) 8f else 2f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "cardElevation"
    )
    
    // Only create pulsating animation for high priority open disputes
    val shouldPulse = remember(priority, status) {
        priority.lowercase() == "high" && status.lowercase() == "open"
    }
    
    // Pulsating animation for high priority disputes
    val infiniteTransition = rememberInfiniteTransition(label = "priorityPulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = if (shouldPulse) 0.6f else 0f,
        targetValue = if (shouldPulse) 1f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = cardElevation.dp,
                shape = RoundedCornerShape(16.dp),
                spotColor = statusColor.copy(alpha = 0.3f)
            )
            .border(
                width = if (priority.lowercase() == "high" && status.lowercase() == "open") 2.dp else 0.dp,
                color = priorityColor.copy(alpha = pulseAlpha),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { 
                onClick()
                expanded = !expanded 
            },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column {
            // Header section with status and priority indicators
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                MaterialTheme.colorScheme.surface
                            )
                        )
                    )
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Category icon with background
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                color = getCategoryColor(category).copy(alpha = 0.15f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = getCategoryIcon(category),
                            contentDescription = null,
                            tint = getCategoryColor(category),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    // Title and dispute ID
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ID: $disputeId",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            
                            Spacer(modifier = Modifier.width(8.dp))
                            
                            // Time since creation
                            Icon(
                                imageVector = Icons.Default.AccessTime,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            
                            Spacer(modifier = Modifier.width(4.dp))
                            
                            // Memoize formatted time strings
                            val formattedCreatedDate = remember(createdDate) {
                                formatDateTime(createdDate)
                            }
                            
                            val timeAgo = remember(createdDate) {
                                getTimeAgo(createdDate)
                            }
                            
                            Text(
                                text = timeAgo,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    
                    // Status and priority indicators
                    Column(
                        horizontalAlignment = Alignment.End
                    ) {
                        // Status badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(statusColor.copy(alpha = 0.1f))
                                .border(
                                    width = 1.dp,
                                    color = statusColor.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(statusColor)
                                )
                                
                                Spacer(modifier = Modifier.width(6.dp))
                                
                                Text(
                                    text = formatStatus(status),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = statusColor
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        // Priority chip
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(priorityColor.copy(alpha = 0.1f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = priority.replaceFirstChar { 
                                    if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() 
                                } + " Priority",
                                style = MaterialTheme.typography.labelSmall,
                                color = priorityColor
                            )
                        }
                    }
                }
            }
            
            // Brief description (always visible)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = if (expanded) 5 else 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            
            // Raised by and assigned to information
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Raised by
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (raisedByRole.lowercase() == "customer") 
                            Icons.Default.Person else Icons.Default.DirectionsCar,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    
                    Spacer(modifier = Modifier.width(4.dp))
                    
                    Text(
                        text = "By: $raisedBy",
                        style = MaterialTheme.typography.bodySmall
                    )
                    
                    Spacer(modifier = Modifier.width(4.dp))
                    
                    Text(
                        text = "($raisedByRole)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                // Assigned to
                if (assignedTo != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Assignment,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        
                        Spacer(modifier = Modifier.width(4.dp))
                        
                        Text(
                            text = "Assigned: $assignedTo",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
            
            // Expandable details section
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(animationSpec = tween(300)) + expandVertically(animationSpec = tween(300)),
                exit = fadeOut(animationSpec = tween(200)) + shrinkVertically(animationSpec = tween(200))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Timeline section
                    val formattedCreatedDate = remember(createdDate) {
                        formatDateTime(createdDate)
                    }
                    TimelineItem(
                        title = "Dispute Created",
                        time = formattedCreatedDate,
                        icon = Icons.Default.FiberNew,
                        iconTint = MaterialTheme.colorScheme.primary
                    )
                    
                    if (lastUpdatedDate > createdDate) {
                        TimelineItem(
                            title = "Last Updated",
                            time = formatDateTime(lastUpdatedDate),
                            icon = Icons.Default.Update,
                            iconTint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Action buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // View details button
                        OutlinedButton(
                            onClick = onViewDetails,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("View Details")
                        }
                        
                        // Status-specific action buttons
                        when (status.lowercase()) {
                            "open" -> {
                                if (onAssign != null) {
                                    Button(
                                        onClick = onAssign,
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF1976D2)
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Assignment,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Assign")
                                    }
                                }
                            }
                            "in_progress" -> {
                                if (onResolve != null) {
                                    Button(
                                        onClick = onResolve,
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF4CAF50)
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Resolve")
                                    }
                                }
                                
                                if (onEscalate != null) {
                                    Button(
                                        onClick = onEscalate,
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFF44336)
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.TrendingUp,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Escalate")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Timeline item component for displaying events in a timeline.
 */
@Composable
private fun TimelineItem(
    title: String,
    time: String,
    icon: ImageVector,
    iconTint: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Timeline icon
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(iconTint.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        // Event details
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            
            Text(
                text = time,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Helper function to get an icon based on the dispute category.
 */
private fun getCategoryIcon(category: String): ImageVector {
    return when (category.lowercase()) {
        "payment" -> Icons.Default.AttachMoney
        "service" -> Icons.Default.MiscellaneousServices
        "delivery" -> Icons.Default.LocalShipping
        "technical" -> Icons.Default.Build
        "other" -> Icons.Default.Help
        else -> Icons.Default.Info
    }
}

/**
 * Helper function to get a color based on the dispute category.
 */
private fun getCategoryColor(category: String): Color {
    return when (category.lowercase()) {
        "payment" -> Color(0xFF4CAF50)
        "service" -> Color(0xFF2196F3)
        "delivery" -> Color(0xFFFFA000)
        "technical" -> Color(0xFF9C27B0)
        "other" -> Color(0xFF607D8B)
        else -> Color(0xFF9E9E9E)
    }
}

/**
 * Helper function to format a status string.
 */
private fun formatStatus(status: String): String {
    return when (status.lowercase()) {
        "in_progress" -> "In Progress"
        else -> status.replaceFirstChar { 
            if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() 
        }
    }
}

/**
 * Helper function to format a timestamp to a readable date and time.
 */
private fun formatDateTime(timestamp: Long): String {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault())
    return dateFormat.format(Date(timestamp))
}

/**
 * Helper function to get a relative time string (e.g., "2 hours ago").
 */
private fun getTimeAgo(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    
    return when {
        diff < 60_000 -> "Just now"
        diff < 3_600_000 -> "${diff / 60_000} min ago"
        diff < 86_400_000 -> "${diff / 3_600_000} hr ago"
        diff < 172_800_000 -> "Yesterday"
        else -> "${diff / 86_400_000} days ago"
    }
}
