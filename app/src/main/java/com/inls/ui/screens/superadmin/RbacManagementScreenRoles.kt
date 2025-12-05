package com.inls.ui.screens.superadmin

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import com.inls.ui.components.dashboard.AnimatedDataCard
import com.inls.ui.viewmodels.SuperAdminViewModel

/**
 * Data class representing a role in the system
 */
data class RoleData(
    val id: String,
    val name: String,
    val description: String,
    val userCount: Int,
    val permissions: List<String>
)

/**
 * RolesTab component for the RbacManagementScreen
 * Displays a list of roles and provides functionality to manage roles and their permissions
 */
@Composable
fun RolesTab(
    viewModel: SuperAdminViewModel = hiltViewModel(),
    searchQuery: String = ""
) {
    // Mock role data
    val roles = remember {
        listOf(
            RoleData(
                id = "1",
                name = "SuperAdmin",
                description = "Full access to all system features and settings",
                userCount = 3,
                permissions = listOf(
                    "manage_users", "manage_roles", "manage_permissions",
                    "manage_unions", "manage_disputes", "view_analytics",
                    "manage_settings", "approve_unions"
                )
            ),
            RoleData(
                id = "2",
                name = "Admin",
                description = "Administrative access with limited system settings",
                userCount = 8,
                permissions = listOf(
                    "manage_users", "view_analytics", "manage_disputes",
                    "view_unions"
                )
            ),
            RoleData(
                id = "3",
                name = "Union Admin",
                description = "Manages a specific union and its drivers",
                userCount = 25,
                permissions = listOf(
                    "manage_union_drivers", "view_union_analytics",
                    "manage_union_disputes", "view_union_trips"
                )
            ),
            RoleData(
                id = "4",
                name = "Driver",
                description = "Access to driver-specific features",
                userCount = 150,
                permissions = listOf(
                    "view_trips", "accept_trips", "view_earnings",
                    "update_profile", "view_disputes"
                )
            ),
            RoleData(
                id = "5",
                name = "Customer",
                description = "Access to customer-specific features",
                userCount = 500,
                permissions = listOf(
                    "book_trips", "view_trip_history", "create_disputes",
                    "update_profile", "make_payments"
                )
            )
        )
    }
    
    // Filter roles based on search query
    val filteredRoles = remember(searchQuery, roles) {
        if (searchQuery.isBlank()) {
            roles
        } else {
            roles.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                it.description.contains(searchQuery, ignoreCase = true)
            }
        }
    }
    
    var selectedRole by remember { mutableStateOf<RoleData?>(null) }
    var showRoleDetailsDialog by remember { mutableStateOf(false) }
    var showAddRoleDialog by remember { mutableStateOf(false) }
    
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
            // Total roles card
            AnimatedDataCard(
                title = "Total Roles",
                value = roles.size.toString(),
                icon = Icons.Outlined.Badge,
                gradientColors = listOf(
                    MaterialTheme.colorScheme.primaryContainer,
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                ),
                modifier = Modifier.weight(1f)
            )
            
            // Total permissions card
            AnimatedDataCard(
                title = "Total Permissions",
                value = roles.flatMap { it.permissions }.distinct().size.toString(),
                icon = Icons.Outlined.Security,
                gradientColors = listOf(
                    MaterialTheme.colorScheme.secondaryContainer,
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                ),
                modifier = Modifier.weight(1f)
            )
        }
        
        // Header with action buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Role Management",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            FilledTonalButton(
                onClick = { showAddRoleDialog = true },
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Role"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Role")
            }
        }
        
        // Roles list
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            itemsIndexed(filteredRoles) { index, role ->
                RoleListItem(
                    role = role,
                    onRoleClick = {
                        selectedRole = role
                        showRoleDetailsDialog = true
                    },
                    animationDelay = index * 50
                )
            }
        }
    }
    
    // Role details dialog
    if (showRoleDetailsDialog && selectedRole != null) {
        RoleDetailsDialog(
            role = selectedRole!!,
            onDismiss = { showRoleDetailsDialog = false },
            onEditRole = { /* TODO: Implement edit role functionality */ }
        )
    }
    
    // Add role dialog
    if (showAddRoleDialog) {
        AddRoleDialog(
            onDismiss = { showAddRoleDialog = false },
            onAddRole = { /* TODO: Implement add role functionality */ }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoleListItem(
    role: RoleData,
    onRoleClick: () -> Unit,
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
                .clickable(onClick = onRoleClick),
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
                        // Role icon based on name
                        val icon = when (role.name) {
                            "SuperAdmin" -> Icons.Filled.AdminPanelSettings
                            "Admin" -> Icons.Filled.ManageAccounts
                            "Union Admin" -> Icons.Filled.Groups
                            "Driver" -> Icons.Filled.DirectionsCar
                            "Customer" -> Icons.Filled.Person
                            else -> Icons.Filled.Badge
                        }
                        
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        
                        Spacer(modifier = Modifier.width(12.dp))
                        
                        Text(
                            text = role.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    SuggestionChip(
                        onClick = { /* No action */ },
                        label = { Text("${role.userCount} Users") },
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = null,
                                modifier = Modifier.size(SuggestionChipDefaults.IconSize)
                            )
                        }
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = role.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Permission count and view button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Permission chips
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val visiblePermissions = role.permissions.take(2)
                        val hiddenCount = role.permissions.size - visiblePermissions.size
                        
                        visiblePermissions.forEach { permission ->
                            Surface(
                                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.height(24.dp)
                            ) {
                                Text(
                                    text = formatPermissionName(permission),
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        
                        if (hiddenCount > 0) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.height(24.dp)
                            ) {
                                Text(
                                    text = "+$hiddenCount more",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    
                    FilledTonalIconButton(
                        onClick = onRoleClick,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Role"
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RoleDetailsDialog(
    role: RoleData,
    onDismiss: () -> Unit,
    onEditRole: (RoleData) -> Unit
) {
    var roleName by remember { mutableStateOf(role.name) }
    var roleDescription by remember { mutableStateOf(role.description) }
    var selectedPermissions by remember { mutableStateOf(role.permissions) }
    
    // All available permissions (mock data)
    val allPermissions = remember {
        listOf(
            "manage_users", "manage_roles", "manage_permissions",
            "manage_unions", "manage_disputes", "view_analytics",
            "manage_settings", "approve_unions", "manage_union_drivers",
            "view_union_analytics", "manage_union_disputes", "view_union_trips",
            "view_trips", "accept_trips", "view_earnings", "update_profile",
            "view_disputes", "book_trips", "view_trip_history", "create_disputes",
            "make_payments"
        )
    }
    
    // Group permissions by category for better organization
    val permissionCategories = remember {
        mapOf(
            "User Management" to listOf("manage_users", "update_profile"),
            "Access Control" to listOf("manage_roles", "manage_permissions"),
            "Union Management" to listOf("manage_unions", "approve_unions", "manage_union_drivers", "view_union_trips"),
            "Analytics" to listOf("view_analytics", "view_union_analytics"),
            "Trip Management" to listOf("view_trips", "accept_trips", "book_trips", "view_trip_history"),
            "Dispute Management" to listOf("manage_disputes", "manage_union_disputes", "create_disputes", "view_disputes"),
            "Finance" to listOf("view_earnings", "make_payments"),
            "System" to listOf("manage_settings")
        )
    }
    
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Role Details",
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
                
                // Role info
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Role name
                    OutlinedTextField(
                        value = roleName,
                        onValueChange = { roleName = it },
                        label = { Text("Role Name") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Badge,
                                contentDescription = null
                            )
                        },
                        singleLine = true
                    )
                    
                    // Role description
                    OutlinedTextField(
                        value = roleDescription,
                        onValueChange = { roleDescription = it },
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
                    
                    // User count (read-only)
                    OutlinedTextField(
                        value = "${role.userCount}",
                        onValueChange = { },
                        label = { Text("Users with this role") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.People,
                                contentDescription = null
                            )
                        },
                        readOnly = true,
                        singleLine = true
                    )
                    
                    Divider(color = MaterialTheme.colorScheme.outlineVariant)
                    
                    // Permissions section
                    Text(
                        text = "Permissions",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Text(
                        text = "Select the permissions for this role",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    // Permissions list with checkboxes grouped by category
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        permissionCategories.forEach { (category, permissions) ->
                            item {
                                Column(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    // Category header
                                    Text(
                                        text = category,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                    
                                    // Permissions in this category
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        permissions.forEach { permission ->
                                            FilterChip(
                                                selected = selectedPermissions.contains(permission),
                                                onClick = {
                                                    selectedPermissions = if (selectedPermissions.contains(permission)) {
                                                        selectedPermissions - permission
                                                    } else {
                                                        selectedPermissions + permission
                                                    }
                                                },
                                                label = { Text(formatPermissionName(permission)) },
                                                leadingIcon = {
                                                    if (selectedPermissions.contains(permission)) {
                                                        Icon(
                                                            imageVector = Icons.Default.Check,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(FilterChipDefaults.IconSize)
                                                        )
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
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
                            val updatedRole = role.copy(
                                name = roleName,
                                description = roleDescription,
                                permissions = selectedPermissions
                            )
                            onEditRole(updatedRole)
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
fun AddRoleDialog(
    onDismiss: () -> Unit,
    onAddRole: (RoleData) -> Unit
) {
    var roleName by remember { mutableStateOf("") }
    var roleDescription by remember { mutableStateOf("") }
    var selectedPermissions by remember { mutableStateOf(listOf<String>()) }
    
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
                    text = "Add New Role",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Form fields
                OutlinedTextField(
                    value = roleName,
                    onValueChange = { roleName = it },
                    label = { Text("Role Name") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Badge,
                            contentDescription = null
                        )
                    }
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                OutlinedTextField(
                    value = roleDescription,
                    onValueChange = { roleDescription = it },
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
                            if (roleName.isNotBlank() && roleDescription.isNotBlank()) {
                                val newRole = RoleData(
                                    id = "new_${System.currentTimeMillis()}",
                                    name = roleName,
                                    description = roleDescription,
                                    userCount = 0,
                                    permissions = selectedPermissions
                                )
                                onAddRole(newRole)
                                onDismiss()
                            }
                        },
                        enabled = roleName.isNotBlank() && roleDescription.isNotBlank()
                    ) {
                        Text("Add Role")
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
