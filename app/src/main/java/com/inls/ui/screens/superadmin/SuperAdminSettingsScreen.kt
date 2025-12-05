package com.inls.ui.screens.superadmin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.inls.ui.components.common.LoadingOverlay
import com.inls.ui.components.dashboard.AdvancedTopAppBar
import com.inls.ui.components.dashboard.TopAppBarAction
import com.inls.ui.components.dashboard.TopAppBarStatus
import com.inls.ui.theme.INLSTheme
import com.inls.ui.viewmodels.SuperAdminViewModel
import kotlinx.coroutines.launch

/**
 * SuperAdminSettingsScreen for managing platform-wide settings
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuperAdminSettingsScreen(
    navController: NavController,
    viewModel: SuperAdminViewModel = hiltViewModel()
) {
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    // Show error message if there is one
    LaunchedEffect(key1 = error) {
        error?.let {
            scope.launch {
                snackBarHostState.showSnackbar(
                    message = it,
                    actionLabel = "Dismiss"
                )
                viewModel.clearError()
            }
        }
    }
    
    // Settings state
    var notificationsEnabled by remember { mutableStateOf(true) }
    var darkModeEnabled by remember { mutableStateOf(false) }
    var dataBackupFrequency by remember { mutableStateOf("Daily") }
    var apiRateLimit by remember { mutableStateOf("5000") }
    var maintenanceMode by remember { mutableStateOf(false) }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var confirmDialogAction by remember { mutableStateOf<() -> Unit>({}) }
    var confirmDialogTitle by remember { mutableStateOf("") }
    var confirmDialogMessage by remember { mutableStateOf("") }
    
    Scaffold(
        topBar = {
            AdvancedTopAppBar(
                title = "Super Admin Settings",
                subtitle = "Configure platform-wide settings",
                navigationIcon = Icons.Default.ArrowBack,
                onNavigationClick = { navController.popBackStack() },
                actions = listOf(
                    TopAppBarAction(
                        icon = Icons.Default.Save,
                        label = "Save",
                        onClick = { 
                            scope.launch {
                                // Save settings logic
                                snackBarHostState.showSnackbar("Settings saved successfully")
                            }
                        },
                        isPrimary = true
                    ),
                    TopAppBarAction(
                        icon = Icons.Default.Refresh,
                        label = "Reset",
                        onClick = { 
                            // Reset settings logic
                            notificationsEnabled = true
                            darkModeEnabled = false
                            dataBackupFrequency = "Daily"
                            apiRateLimit = "5000"
                            maintenanceMode = false
                            
                            scope.launch {
                                snackBarHostState.showSnackbar("Settings reset to defaults")
                            }
                        }
                    )
                ),
                statusIndicator = TopAppBarStatus(
                    text = if (maintenanceMode) "Maintenance Mode Active" else "System Normal",
                    type = if (maintenanceMode) "warning" else "success"
                ),
                useGradientBackground = true,
                useAnimatedBackground = true
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackBarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // General Settings Section
            SettingsSectionHeader(title = "General Settings")
            
            // Notifications Setting
            SettingsToggleItem(
                title = "Enable Notifications",
                description = "Receive alerts for important platform events",
                icon = Icons.Default.Notifications,
                checked = notificationsEnabled,
                onCheckedChange = { notificationsEnabled = it }
            )
            
            // Dark Mode Setting
            SettingsToggleItem(
                title = "Dark Mode",
                description = "Enable dark theme for the application",
                icon = Icons.Default.DarkMode,
                checked = darkModeEnabled,
                onCheckedChange = { darkModeEnabled = it }
            )
            
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            
            // System Settings Section
            SettingsSectionHeader(title = "System Settings")
            
            // Data Backup Setting
            SettingsDropdownItem(
                title = "Data Backup Frequency",
                description = "How often system data should be backed up",
                icon = Icons.Default.Backup,
                value = dataBackupFrequency,
                options = listOf("Hourly", "Daily", "Weekly", "Monthly"),
                onValueChange = { dataBackupFrequency = it }
            )
            
            // API Rate Limit Setting
            SettingsInputItem(
                title = "API Rate Limit",
                description = "Maximum number of API calls per minute",
                icon = Icons.Default.Speed,
                value = apiRateLimit,
                onValueChange = { apiRateLimit = it }
            )
            
            // Maintenance Mode Setting
            SettingsToggleItem(
                title = "Maintenance Mode",
                description = "Put the platform in maintenance mode (users will see maintenance page)",
                icon = Icons.Default.Build,
                checked = maintenanceMode,
                onCheckedChange = { checked ->
                    if (checked) {
                        confirmDialogTitle = "Enable Maintenance Mode"
                        confirmDialogMessage = "Enabling maintenance mode will make the platform inaccessible to all users except SuperAdmins. Are you sure you want to proceed?"
                        confirmDialogAction = { maintenanceMode = true }
                        showConfirmDialog = true
                    } else {
                        maintenanceMode = false
                    }
                }
            )
            
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            
            // Security Settings Section
            SettingsSectionHeader(title = "Security Settings")
            
            // Password Policy Setting
            SettingsActionItem(
                title = "Password Policy",
                description = "Configure password requirements for users",
                icon = Icons.Default.Password,
                onClick = { /* TODO: Navigate to password policy screen */ }
            )
            
            // Two-Factor Authentication Setting
            SettingsActionItem(
                title = "Two-Factor Authentication",
                description = "Configure 2FA settings for the platform",
                icon = Icons.Default.Security,
                onClick = { /* TODO: Navigate to 2FA settings screen */ }
            )
            
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            
            // Danger Zone Section
            SettingsSectionHeader(
                title = "Danger Zone",
                color = MaterialTheme.colorScheme.error
            )
            
            // Reset Platform Data
            SettingsActionItem(
                title = "Reset Platform Data",
                description = "Reset all platform data to initial state (cannot be undone)",
                icon = Icons.Default.DeleteForever,
                iconTint = MaterialTheme.colorScheme.error,
                onClick = {
                    confirmDialogTitle = "Reset Platform Data"
                    confirmDialogMessage = "This will reset ALL platform data to its initial state. This action cannot be undone. Are you absolutely sure you want to proceed?"
                    confirmDialogAction = {
                        scope.launch {
                            snackBarHostState.showSnackbar("Platform reset initiated")
                            // TODO: Implement actual reset functionality
                        }
                    }
                    showConfirmDialog = true
                }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Save Settings Button
            Button(
                onClick = {
                    scope.launch {
                        snackBarHostState.showSnackbar("Settings saved successfully")
                        // TODO: Implement actual settings save functionality
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Save,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save Settings")
            }
        }
        
        if (isLoading) {
            LoadingOverlay()
        }
        
        // Confirmation Dialog
        if (showConfirmDialog) {
            AlertDialog(
                onDismissRequest = { showConfirmDialog = false },
                title = { Text(confirmDialogTitle) },
                text = { Text(confirmDialogMessage) },
                confirmButton = {
                    Button(
                        onClick = {
                            confirmDialogAction()
                            showConfirmDialog = false
                        }
                    ) {
                        Text("Confirm")
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = { showConfirmDialog = false }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun SettingsSectionHeader(
    title: String,
    color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primary
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = color,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

@Composable
fun SettingsToggleItem(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
        
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsDropdownItem(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    options: List<String>,
    onValueChange: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = it }
            ) {
                OutlinedTextField(
                    value = value,
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                    },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    options.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                onValueChange(option)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsInputItem(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    onValueChange: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }
    }
}

@Composable
fun SettingsActionItem(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(24.dp)
        )
        
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
        
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
            modifier = Modifier.size(24.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SuperAdminSettingsScreenPreview() {
    INLSTheme {
        SuperAdminSettingsScreen(navController = rememberNavController())
    }
}
