package com.inls.ui.components.login.forms

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.inls.BuildConfig
import com.inls.data.local.db.seeder.DemoUserCredential
import com.inls.ui.theme.INLSTheme
import java.util.Locale

/**
 * A dropdown component for selecting demo users in debug builds.
 * This component is only visible in debug builds and allows quick selection
 * of demo user credentials for testing purposes.
 *
 * @param demoUsers List of demo user credentials to display
 * @param onUserSelected Callback when a user is selected
 * @param modifier Modifier to be applied to the component
 */
@Composable
fun DemoUserDropdown(
    demoUsers: List<DemoUserCredential>,
    onUserSelected: (DemoUserCredential) -> Unit,
    modifier: Modifier = Modifier
) {
    // Only show in debug builds
    if (!BuildConfig.DEBUG || demoUsers.isEmpty()) {
        return
    }

    var expanded by remember { mutableStateOf(false) }
    var selectedUser by remember { mutableStateOf<DemoUserCredential?>(null) }

    AnimatedVisibility(
        visible = true,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
    ) {
        Column(modifier = modifier.fillMaxWidth()) {
            Text(
                text = "Demo Users",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { expanded = true },
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Select Demo User",
                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier
                            .size(24.dp)
                            .padding(end = 8.dp)
                    )
                    
                    Text(
                        text = selectedUser?.getDisplayName() ?: "Select Demo User",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Expand",
                        tint = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
                
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surface)
                ) {
                    // Group users by role
                    val groupedUsers = demoUsers.groupBy { it.role }
                    val sortedRoles = listOf("customer", "driver", "union_admin", "super_admin")
                        .filter { role -> groupedUsers.containsKey(role) }
                    
                    sortedRoles.forEachIndexed { roleIndex, role ->
                        if (roleIndex > 0) {
                            Divider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                        }
                        
                        // Role header
                        val roleDisplay = when (role) {
                            "customer" -> "Customers"
                            "driver" -> "Drivers"
                            "union_admin" -> "Union Admins"
                            "super_admin" -> "Super Admins"
                            else -> role.replaceFirstChar {
                                if (it.isLowerCase()) it.titlecase(
                                    Locale.getDefault()
                                ) else it.toString()
                            }
                        }
                        
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = roleDisplay,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        
                        // Users in this role
                        groupedUsers[role]?.forEach { user ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = user.name,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                },
                                onClick = {
                                    selectedUser = user
                                    expanded = false
                                    onUserSelected(user)
                                },
                                trailingIcon = {
                                    Text(
                                        text = user.email,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DemoUserDropdownPreview() {
    INLSTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            val demoUsers = listOf(
                DemoUserCredential("Rahul Sharma", "rahul@example.com", "password123", "customer"),
                DemoUserCredential("Priya Singh", "priya@example.com", "password123", "customer"),
                DemoUserCredential("Rajesh Kumar", "rajesh@example.com", "password123", "driver"),
                DemoUserCredential("Union Admin 1", "union.admin1@example.com", "password123", "union_admin"),
                DemoUserCredential("Akshay Gupta", "akshay@inls.com", "admin123", "super_admin")
            )
            
            DemoUserDropdown(
                demoUsers = demoUsers,
                onUserSelected = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
