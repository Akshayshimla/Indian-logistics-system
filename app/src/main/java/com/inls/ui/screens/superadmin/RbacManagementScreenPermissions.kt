package com.inls.ui.screens.superadmin

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import com.inls.ui.components.dashboard.AnimatedDataCard
import com.inls.ui.viewmodels.SuperAdminViewModel

/**
 * Data class representing a permission in the system
 */
data class PermissionData(
    val id: String,
    val name: String,
    val description: String,
    val category: String,
    val rolesCount: Int
)

/**
 * PermissionsTab component for the RbacManagementScreen
 * Displays a list of permissions and provides functionality to manage permissions
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionsTab(
    viewModel: SuperAdminViewModel = hiltViewModel(),
    searchQuery: String = ""
) {
    // Mock permission data
    val permissions = remember {
        listOf(
            PermissionData(
                id = "1",
                name = "manage_users",
                description = "Create, edit, and delete user accounts",
                category = "User Management",
                rolesCount = 2
            ),
            PermissionData(
                id = "2",
                name = "manage_roles",
                description = "Create, edit, and delete roles",
                category = "Access Control",
                rolesCount = 1
            ),
            PermissionData(
                id = "3",
                name = "manage_permissions",
                description = "Create, edit, and delete permissions",
                category = "Access Control",
                rolesCount = 1
            ),
            PermissionData(
                id = "4",
                name = "manage_unions",
                description = "Create, edit, and delete unions",
                category = "Union Management",
                rolesCount = 2
            ),
            PermissionData(
                id = "5",
                name = "approve_unions",
                description = "Approve or reject union registrations",
                category = "Union Management",
                rolesCount = 1
            ),
            PermissionData(
                id = "6",
                name = "view_analytics",
                description = "View platform analytics and reports",
                category = "Analytics",
                rolesCount = 2
            ),
            PermissionData(
                id = "7",
                name = "manage_disputes",
                description = "Manage and resolve disputes",
                category = "Dispute Management",
                rolesCount = 2
            ),
            PermissionData(
                id = "8",
                name = "manage_settings",
                description = "Configure system settings",
                category = "System",
                rolesCount = 1
            ),
            PermissionData(
                id = "9",
                name = "view_union_analytics",
                description = "View analytics for a specific union",
                category = "Analytics",
                rolesCount = 1
            ),
            PermissionData(
                id = "10",
                name = "manage_union_drivers",
                description = "Manage drivers within a union",
                category = "Union Management",
                rolesCount = 1
            ),
            PermissionData(
                id = "11",
                name = "view_union_trips",
                description = "View trips for a specific union",
                category = "Trip Management",
                rolesCount = 1
            ),
            PermissionData(
                id = "12",
                name = "view_trips",
                description = "View trip information",
                category = "Trip Management",
                rolesCount = 2
            ),
            PermissionData(
                id = "13",
                name = "accept_trips",
                description = "Accept or reject trip assignments",
                category = "Trip Management",
                rolesCount = 1
            ),
            PermissionData(
                id = "14",
                name = "view_earnings",
                description = "View earnings and payment history",
                category = "Finance",
                rolesCount = 1
            ),
            PermissionData(
                id = "15",
                name = "update_profile",
                description = "Update user profile information",
                category = "User Management",
                rolesCount = 3
            )
        )
    }
    
    // Get unique categories
    val categories = remember {
        permissions.map { it.category }.distinct()
    }
    
    // Filter permissions based on search query
    val filteredPermissions = remember(searchQuery, permissions) {
        if (searchQuery.isBlank()) {
            permissions
        } else {
            permissions.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                it.description.contains(searchQuery, ignoreCase = true) ||
                it.category.contains(searchQuery, ignoreCase = true)
            }
        }
    }
    
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var selectedPermission by remember { mutableStateOf<PermissionData?>(null) }
    var showPermissionDetailsDialog by remember { mutableStateOf(false) }
    var showAddPermissionDialog by remember { mutableStateOf(false) }
    
    // Filter permissions by selected category
    val displayedPermissions = remember(selectedCategory, filteredPermissions) {
        if (selectedCategory == null) {
            filteredPermissions
        } else {
            filteredPermissions.filter { it.category == selectedCategory }
        }
    }
    
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Header with summary metrics
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Total permissions card
            AnimatedDataCard(
                title = "Total Permissions",
                value = permissions.size.toString(),
                icon = Icons.Outlined.Security,
                gradientColors = listOf(
                    MaterialTheme.colorScheme.primaryContainer,
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                ),
                modifier = Modifier.weight(1f)
            )
            
            // Categories card
            AnimatedDataCard(
                title = "Categories",
                value = permissions.map { it.category }.distinct().size.toString(),
                icon = Icons.Outlined.Category,
                gradientColors = listOf(
                    MaterialTheme.colorScheme.tertiaryContainer,
                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
                ),
                modifier = Modifier.weight(1f)
            )
        }
        
        // Category filter chips
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            Text(
                text = "Filter by Category",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text("All") }
                )
                
                categories.forEach { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category) }
                    )
                }
            }
        }
        
        // Header with action buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Permission Management",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            FilledTonalButton(
                onClick = { showAddPermissionDialog = true },
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Permission"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Permission")
            }
        }
        
        // Permissions list
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            itemsIndexed(displayedPermissions) { index, permission ->
                PermissionListItem(
                    permission = permission,
                    onPermissionClick = {
                        selectedPermission = permission
                        showPermissionDetailsDialog = true
                    },
                    animationDelay = index * 50
                )
            }
        }
    }
    
    // Permission details dialog
    if (showPermissionDetailsDialog && selectedPermission != null) {
        PermissionDetailsDialog(
            permission = selectedPermission!!,
            onDismiss = { showPermissionDetailsDialog = false },
            onEditPermission = { /* TODO: Implement edit permission functionality */ }
        )
    }
    
    // Add permission dialog
    if (showAddPermissionDialog) {
        AddPermissionDialog(
            categories = categories,
            onDismiss = { showAddPermissionDialog = false },
            onAddPermission = { /* TODO: Implement add permission functionality */ }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionListItem(
    permission: PermissionData,
    onPermissionClick: () -> Unit,
    animationDelay: Int = 0
) {
    var visible by remember { mutableStateOf(false) }
    
    LaunchedEffect(key1 = Unit) {
        visible = true
    }
    
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(durationMillis = 300, delayMillis = animationDelay)),
        exit = fadeOut()
    ) {
        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onPermissionClick),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Permission icon based on category
                        val icon = when (permission.category) {
                            "User Management" -> Icons.Filled.People
                            "Access Control" -> Icons.Filled.Security
                            "Union Management" -> Icons.Filled.Business
                            "Analytics" -> Icons.Filled.BarChart
                            "Trip Management" -> Icons.Filled.DirectionsCar
                            "Dispute Management" -> Icons.Filled.Gavel
                            "Finance" -> Icons.Filled.AttachMoney
                            "System" -> Icons.Filled.Settings
                            else -> Icons.Filled.Lock
                        }
                        
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        
                        Spacer(modifier = Modifier.width(12.dp))
                        
                        Text(
                            text = formatPermissionName(permission.name),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    // Category chip
                    SuggestionChip(
                        onClick = { /* No action */ },
                        label = { Text(permission.category) },
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Category,
                                contentDescription = null,
                                modifier = Modifier.size(SuggestionChipDefaults.IconSize)
                            )
                        }
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = permission.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Roles count and edit button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AssistChip(
                        onClick = { /* No action */ },
                        label = { Text("${permission.rolesCount} Roles") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Badge,
                                contentDescription = null,
                                modifier = Modifier.size(AssistChipDefaults.IconSize)
                            )
                        }
                    )
                    
                    FilledTonalIconButton(
                        onClick = onPermissionClick,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Permission"
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionDetailsDialog(
    permission: PermissionData,
    onDismiss: () -> Unit,
    onEditPermission: (PermissionData) -> Unit
) {
    var permissionName by remember { mutableStateOf(permission.name) }
    var permissionDescription by remember { mutableStateOf(permission.description) }
    var permissionCategory by remember { mutableStateOf(permission.category) }
    
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Permission Details",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close"
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Permission info
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Permission name
                    OutlinedTextField(
                        value = permissionName,
                        onValueChange = { permissionName = it },
                        label = { Text("Permission Name") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null
                            )
                        },
                        singleLine = true
                    )
                    
                    // Permission description
                    OutlinedTextField(
                        value = permissionDescription,
                        onValueChange = { permissionDescription = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = null
                            )
                        },
                        minLines = 2,
                        maxLines = 3
                    )
                    
                    // Permission category
                    OutlinedTextField(
                        value = permissionCategory,
                        onValueChange = { permissionCategory = it },
                        label = { Text("Category") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Category,
                                contentDescription = null
                            )
                        },
                        singleLine = true
                    )
                    
                    // Roles count (read-only)
                    OutlinedTextField(
                        value = "${permission.rolesCount}",
                        onValueChange = { },
                        label = { Text("Roles using this permission") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Badge,
                                contentDescription = null
                            )
                        },
                        readOnly = true,
                        singleLine = true
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss
                    ) {
                        Text("Cancel")
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Button(
                        onClick = {
                            val updatedPermission = permission.copy(
                                name = permissionName,
                                description = permissionDescription,
                                category = permissionCategory
                            )
                            onEditPermission(updatedPermission)
                            onDismiss()
                        }
                    ) {
                        Text("Save Changes")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPermissionDialog(
    categories: List<String>,
    onDismiss: () -> Unit,
    onAddPermission: (PermissionData) -> Unit
) {
    var permissionName by remember { mutableStateOf("") }
    var permissionDescription by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(categories.firstOrNull() ?: "") }
    var showCategoryDropdown by remember { mutableStateOf(false) }
    
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                // Header
                Text(
                    text = "Add New Permission",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Form fields
                OutlinedTextField(
                    value = permissionName,
                    onValueChange = { permissionName = it },
                    label = { Text("Permission Name") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null
                        )
                    },
                    placeholder = { Text("e.g., manage_users") },
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                OutlinedTextField(
                    value = permissionDescription,
                    onValueChange = { permissionDescription = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null
                        )
                    },
                    placeholder = { Text("Describe what this permission allows") },
                    minLines = 2,
                    maxLines = 3
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Category dropdown
                ExposedDropdownMenuBox(
                    expanded = showCategoryDropdown,
                    onExpandedChange = { showCategoryDropdown = it }
                ) {
                    OutlinedTextField(
                        value = selectedCategory,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Category,
                                contentDescription = null
                            )
                        },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = showCategoryDropdown)
                        },
                        colors = ExposedDropdownMenuDefaults.textFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    
                    ExposedDropdownMenu(
                        expanded = showCategoryDropdown,
                        onDismissRequest = { showCategoryDropdown = false }
                    ) {
                        categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category) },
                                onClick = {
                                    selectedCategory = category
                                    showCategoryDropdown = false
                                }
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss
                    ) {
                        Text("Cancel")
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Button(
                        onClick = {
                            // Validate inputs
                            if (permissionName.isNotBlank() && permissionDescription.isNotBlank() && selectedCategory.isNotBlank()) {
                                val newPermission = PermissionData(
                                    id = "new_${System.currentTimeMillis()}",
                                    name = permissionName,
                                    description = permissionDescription,
                                    category = selectedCategory,
                                    rolesCount = 0
                                )
                                onAddPermission(newPermission)
                                onDismiss()
                            }
                        },
                        enabled = permissionName.isNotBlank() && permissionDescription.isNotBlank() && selectedCategory.isNotBlank()
                    ) {
                        Text("Add Permission")
                    }
                }
            }
        }
    }
}

// Helper function to format permission names for display
private fun formatPermissionName(permission: String): String {
    return permission.split("_")
        .joinToString(" ") { it.replaceFirstChar { char -> char.uppercase() } }
}
