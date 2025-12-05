package com.inls.ui.components.dashboard

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inls.ui.theme.INLSTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Advanced Quick Actions Menu component with nested submenus, animations, and modern UI elements.
 *
 * @param actionGroups List of action groups to display in the menu
 * @param modifier Modifier for the component
 */
@Composable
fun AdvancedQuickActionsMenu(
    actionGroups: List<ActionGroup>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section title with animated underline
        Box(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Quick Actions",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            val infiniteTransition = rememberInfiniteTransition(label = "underlineAnimation")
            val translateAnim by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 48f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1500, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "underlineTranslate"
            )

            Box(
                modifier = Modifier
                    .padding(top = 36.dp)
                    .width(120.dp)
                    .height(3.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.tertiary,
                                MaterialTheme.colorScheme.primary
                            ),
                            startX = translateAnim,
                            endX = translateAnim + 120f
                        ),
                        shape = RoundedCornerShape(1.dp)
                    )
            )
        }

        // Action groups with staggered animation
        actionGroups.forEachIndexed { index, actionGroup ->
            key(actionGroup.id) {
                var visible by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    delay(index * 100L)
                    visible = true
                }

                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(300)) + expandVertically(tween(300)),
                    exit = fadeOut(tween(300)) + shrinkVertically(tween(300))
                ) {
                    ActionGroupCard(actionGroup = actionGroup)
                }
            }
        }
    }
}

/**
 * Card component for displaying an action group with expandable submenu.
 *
 * @param actionGroup The action group to display
 * @param modifier Modifier for the component
 */
@Composable
fun ActionGroupCard(
    actionGroup: ActionGroup,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val cornerRadius = 16.dp
    val scope = rememberCoroutineScope()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(cornerRadius),
                spotColor = actionGroup.gradientColors.first().copy(alpha = 0.5f)
            ),
        shape = RoundedCornerShape(cornerRadius),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column {
            // Main card header with gradient background
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.linearGradient(actionGroup.gradientColors)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = rememberRipple(bounded = true),
                        onClick = { expanded = !expanded }
                    )
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Animated icon container
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        val rotation by animateFloatAsState(
                            targetValue = if (expanded) 180f else 0f,
                            animationSpec = tween(300),
                            label = "iconRotation"
                        )

                        Icon(
                            imageVector = actionGroup.icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier
                                .size(28.dp)
                                .graphicsLayer {
                                    if (actionGroup.rotateIconWhenExpanded) {
                                        rotationZ = rotation
                                    }
                                }
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // Title and description
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = actionGroup.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = actionGroup.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.8f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Badge for showing count (if applicable)
                    if (actionGroup.badgeCount > 0) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.3f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = actionGroup.badgeCount.toString(),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Expand/collapse indicator
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (expanded) "Collapse" else "Expand",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Expandable submenu
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(tween(300)) + expandVertically(tween(300)),
                exit = fadeOut(tween(300)) + shrinkVertically(tween(300))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        )
                ) {
                    // Submenu items with staggered animation
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 300.dp) // Add maximum height constraint
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(actionGroup.actions) { action ->
                            key(action.id) {
                                var itemVisible by remember { mutableStateOf(false) }

                                LaunchedEffect(expanded) {
                                    if (expanded) {
                                        delay(100L)
                                        itemVisible = true
                                    } else {
                                        itemVisible = false
                                    }
                                }

                                AnimatedVisibility(
                                    visible = itemVisible,
                                    enter = fadeIn(tween(300)) + slideInHorizontally(tween(300)),
                                    exit = fadeOut(tween(300))
                                ) {
                                    AdvancedActionItem(
                                        action = action,
                                        gradientColors = actionGroup.gradientColors,
                                        onClick = {
                                            scope.launch {
                                                action.onClick()
                                                // Optional: auto-collapse after selection
                                                // delay(300)
                                                // expanded = false
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // View all button (if applicable)
                    if (actionGroup.viewAllAction != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
                                )
                                .clickable(onClick = actionGroup.viewAllAction)
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "View All",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Medium
                                )

                                Spacer(modifier = Modifier.width(4.dp))

                                Icon(
                                    imageVector = Icons.Default.ArrowForward,
                                    contentDescription = "View All",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Advanced action item component with modern styling and animations.
 *
 * @param action The action to display
 * @param gradientColors Colors for the gradient background
 * @param onClick Callback when the action is clicked
 */
@Composable
fun AdvancedActionItem(
    action: Action,
    gradientColors: List<Color>,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = tween(100),
        label = "pressScale"
    )

    val alpha by animateFloatAsState(
        targetValue = if (action.isDisabled) 0.6f else 1f,
        animationSpec = tween(300),
        label = "disabledAlpha"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(alpha)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = interactionSource,
                    indication = rememberRipple(bounded = true),
                    enabled = !action.isDisabled,
                    onClick = onClick
                )
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon with gradient background
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        brush = Brush.linearGradient(gradientColors.map { it.copy(alpha = 0.8f) })
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = action.icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Text content
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = action.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )

                if (action.subtitle != null) {
                    Text(
                        text = action.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Badge or status indicator (if applicable)
            if (action.badge != null) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(action.badge.color),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = action.badge.text,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Chevron indicator
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Data class representing a group of related actions.
 */
data class ActionGroup(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val gradientColors: List<Color>,
    val actions: List<Action>,
    val badgeCount: Int = 0,
    val rotateIconWhenExpanded: Boolean = false,
    val viewAllAction: (() -> Unit)? = null
)

/**
 * Data class representing an individual action item.
 */
data class Action(
    val id: String,
    val title: String,
    val subtitle: String? = null,
    val icon: ImageVector,
    val onClick: () -> Unit,
    val isDisabled: Boolean = false,
    val badge: Badge? = null
)

/**
 * Data class representing a badge that can be displayed on an action item.
 */
data class Badge(
    val text: String,
    val color: Color
)

@Preview(showBackground = true)
@Composable
fun AdvancedQuickActionsMenuPreview() {
    INLSTheme {
        AdvancedQuickActionsMenu(
            actionGroups = listOf(
                ActionGroup(
                    id = "unions",
                    title = "Manage Unions",
                    description = "View, approve, or suspend truck unions",
                    icon = Icons.Default.Groups,
                    gradientColors = listOf(Color(0xFF1976D2), Color(0xFF64B5F6)),
                    badgeCount = 3,
                    actions = listOf(
                        Action(
                            id = "view_unions",
                            title = "View All Unions",
                            subtitle = "Manage existing unions",
                            icon = Icons.Default.List,
                            onClick = {}
                        ),
                        Action(
                            id = "create_union",
                            title = "Create New Union",
                            subtitle = "Register a new truck union",
                            icon = Icons.Default.Add,
                            onClick = {}
                        ),
                        Action(
                            id = "pending_approvals",
                            title = "Pending Approvals",
                            subtitle = "3 unions awaiting approval",
                            icon = Icons.Default.Pending,
                            onClick = {},
                            badge = Badge(
                                text = "3",
                                color = Color(0xFFF57C00)
                            )
                        )
                    ),
                    viewAllAction = {}
                ),
                ActionGroup(
                    id = "disputes",
                    title = "Dispute Center",
                    description = "Handle customer and driver complaints",
                    icon = Icons.Default.Gavel,
                    gradientColors = listOf(Color(0xFF7B1FA2), Color(0xFFBA68C8)),
                    actions = listOf(
                        Action(
                            id = "open_disputes",
                            title = "View Open Disputes",
                            subtitle = "Requires immediate attention",
                            icon = Icons.Default.Warning,
                            onClick = {}
                        ),
                        Action(
                            id = "resolved_disputes",
                            title = "View Resolved Disputes",
                            subtitle = "Previously handled cases",
                            icon = Icons.Default.CheckCircle,
                            onClick = {}
                        )
                    )
                )
            ),
            modifier = Modifier.padding(16.dp)
        )
    }
}
