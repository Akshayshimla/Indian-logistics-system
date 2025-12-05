package com.inls.ui.screens.driver

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.inls.ui.theme.INLSTheme

/**
 * DriverSettingsScreen allows drivers to manage their app settings
 */
@Composable
fun DriverSettingsScreen(
    navController: NavController,
    viewModel: DriverSettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Scaffold(
        topBar = {
            SmallTopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        DriverSettingsContent(
            modifier = Modifier.padding(paddingValues),
            uiState = uiState,
            onLanguageChange = { language -> viewModel.updateLanguage(language) },
            onNotificationToggle = { enabled -> viewModel.updateNotificationSettings(enabled) },
            onDarkModeToggle = { enabled -> viewModel.updateDarkModeSettings(enabled) },
            onLocationPermissionToggle = { enabled -> viewModel.updateLocationPermissionSettings(enabled) },
            onLogout = { viewModel.logout() }
        )
    }
}

@Composable
fun DriverSettingsContent(
    modifier: Modifier = Modifier,
    uiState: DriverSettingsUiState,
    onLanguageChange: (String) -> Unit,
    onNotificationToggle: (Boolean) -> Unit,
    onDarkModeToggle: (Boolean) -> Unit,
    onLocationPermissionToggle: (Boolean) -> Unit,
    onLogout: () -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        if (uiState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center)
            )
        } else if (uiState.error != null) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Error: ${uiState.error}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // Account Settings
                SettingsSectionHeader(title = "Account")
                
                SettingsItem(
                    icon = Icons.Default.Person,
                    title = "Profile",
                    subtitle = "View and edit your profile information",
                    onClick = { /* Navigate to profile screen */ }
                )
                
                SettingsItem(
                    icon = Icons.Default.Lock,
                    title = "Change Password",
                    subtitle = "Update your account password",
                    onClick = { /* Navigate to change password screen */ }
                )
                
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                
                // App Settings
                SettingsSectionHeader(title = "App Settings")
                
                // Language Settings
                var languageExpanded by remember { mutableStateOf(false) }
                SettingsItem(
                    icon = Icons.Default.Language,
                    title = "Language",
                    subtitle = when (uiState.language) {
                        "en" -> "English"
                        "hi" -> "हिंदी (Hindi)"
                        else -> "English"
                    },
                    onClick = { languageExpanded = true },
                    trailing = {
                        Box {
                            IconButton(onClick = { languageExpanded = true }) {
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Select Language"
                                )
                            }
                            
                            DropdownMenu(
                                expanded = languageExpanded,
                                onDismissRequest = { languageExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("English") },
                                    onClick = {
                                        onLanguageChange("en")
                                        languageExpanded = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("हिंदी (Hindi)") },
                                    onClick = {
                                        onLanguageChange("hi")
                                        languageExpanded = false
                                    }
                                )
                            }
                        }
                    }
                )
                
                // Notification Settings
                SettingsItem(
                    icon = Icons.Default.Notifications,
                    title = "Notifications",
                    subtitle = "Enable or disable push notifications",
                    onClick = { },
                    trailing = {
                        Switch(
                            checked = uiState.notificationsEnabled,
                            onCheckedChange = onNotificationToggle
                        )
                    }
                )
                
                // Dark Mode Settings
                SettingsItem(
                    icon = Icons.Default.DarkMode,
                    title = "Dark Mode",
                    subtitle = "Enable or disable dark theme",
                    onClick = { },
                    trailing = {
                        Switch(
                            checked = uiState.darkModeEnabled,
                            onCheckedChange = onDarkModeToggle
                        )
                    }
                )
                
                // Location Permission Settings
                SettingsItem(
                    icon = Icons.Default.LocationOn,
                    title = "Location Services",
                    subtitle = "Allow app to access your location",
                    onClick = { },
                    trailing = {
                        Switch(
                            checked = uiState.locationPermissionEnabled,
                            onCheckedChange = onLocationPermissionToggle
                        )
                    }
                )
                
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                
                // Support Settings
                SettingsSectionHeader(title = "Support")
                
                SettingsItem(
                    icon = Icons.Default.Help,
                    title = "Help & Support",
                    subtitle = "Get help with the app",
                    onClick = { /* Navigate to support screen */ }
                )
                
                SettingsItem(
                    icon = Icons.Default.Info,
                    title = "About",
                    subtitle = "App version and information",
                    onClick = { /* Show about dialog */ }
                )
                
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                
                // Logout Button
                Button(
                    onClick = onLogout,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize)
                    )
                    Spacer(modifier = Modifier.width(ButtonDefaults.IconSpacing))
                    Text("Logout")
                }
            }
        }
    }
}

@Composable
fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

@Composable
fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    trailing: @Composable (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(end = 16.dp)
            )
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            trailing?.invoke()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DriverSettingsScreenPreview() {
    INLSTheme {
        DriverSettingsScreen(navController = rememberNavController())
    }
}
