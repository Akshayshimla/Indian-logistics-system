package com.inls.ui.screens.driver

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.inls.R
import com.inls.ui.navigation.NavRoutes
import com.inls.ui.theme.INLSTheme

/**
 * DriverProfileScreen displays the driver's profile information
 */
@Composable
fun DriverProfileScreen(
    navController: NavController,
    viewModel: DriverProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Scaffold(
        topBar = {
            SmallTopAppBar(
                title = { Text("My Profile") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate(NavRoutes.DriverSettings.route) }) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        DriverProfileContent(
            modifier = Modifier.padding(paddingValues),
            uiState = uiState,
            onEditProfileClick = { /* Navigate to edit profile screen */ },
            onKycClick = { navController.navigate(NavRoutes.DriverKycUpload.route) }
        )
    }
}

@Composable
fun DriverProfileContent(
    modifier: Modifier = Modifier,
    uiState: DriverProfileUiState,
    onEditProfileClick: () -> Unit,
    onKycClick: () -> Unit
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
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Profile Picture
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.profilePictureUrl != null) {
                        // In a real app, you would use a library like Coil to load the image
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_foreground),
                            contentDescription = "Profile Picture",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Text(
                            text = uiState.firstName.firstOrNull()?.toString() ?: "",
                            style = MaterialTheme.typography.headlineLarge
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Name
                Text(
                    text = "${uiState.firstName} ${uiState.lastName}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                
                // Driver ID
                Text(
                    text = "Driver ID: ${uiState.driverId}",
                    style = MaterialTheme.typography.bodyMedium
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Edit Profile Button
                Button(
                    onClick = onEditProfileClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize)
                    )
                    Spacer(modifier = Modifier.width(ButtonDefaults.IconSpacing))
                    Text("Edit Profile")
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Profile Information
                ProfileInfoSection(
                    phoneNumber = uiState.phoneNumber,
                    email = uiState.email,
                    address = uiState.address,
                    joinDate = uiState.joinDate,
                    kycStatus = uiState.kycStatus,
                    onKycClick = onKycClick
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Vehicle Information
                if (uiState.hasVehicle) {
                    VehicleInfoSection(
                        vehicleNumber = uiState.vehicleNumber,
                        vehicleType = uiState.vehicleType,
                        vehicleModel = uiState.vehicleModel,
                        vehicleCapacity = uiState.vehicleCapacity
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Statistics
                StatisticsSection(
                    tripsCompleted = uiState.tripsCompleted,
                    totalEarnings = uiState.totalEarnings,
                    averageRating = uiState.averageRating
                )
            }
        }
    }
}

@Composable
fun ProfileInfoSection(
    phoneNumber: String,
    email: String,
    address: String,
    joinDate: String,
    kycStatus: String,
    onKycClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Personal Information",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            ProfileInfoItem(
                icon = Icons.Default.Phone,
                label = "Phone",
                value = phoneNumber
            )
            
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            
            ProfileInfoItem(
                icon = Icons.Default.Email,
                label = "Email",
                value = email
            )
            
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            
            ProfileInfoItem(
                icon = Icons.Default.Home,
                label = "Address",
                value = address
            )
            
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            
            ProfileInfoItem(
                icon = Icons.Default.DateRange,
                label = "Joined On",
                value = joinDate
            )
            
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.VerifiedUser,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "KYC Status",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    
                    val (statusText, statusColor) = when (kycStatus.lowercase()) {
                        "approved" -> "Approved" to MaterialTheme.colorScheme.primary
                        "rejected" -> "Rejected" to MaterialTheme.colorScheme.error
                        else -> "Pending" to MaterialTheme.colorScheme.tertiary
                    }
                    
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = statusColor,
                        fontWeight = FontWeight.Medium
                    )
                }
                
                if (kycStatus.lowercase() != "approved") {
                    TextButton(onClick = onKycClick) {
                        Text("Update KYC")
                    }
                }
            }
        }
    }
}

@Composable
fun VehicleInfoSection(
    vehicleNumber: String,
    vehicleType: String,
    vehicleModel: String,
    vehicleCapacity: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Vehicle Information",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            ProfileInfoItem(
                icon = Icons.Default.DirectionsCar,
                label = "Vehicle Number",
                value = vehicleNumber
            )
            
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            
            ProfileInfoItem(
                icon = Icons.Default.Category,
                label = "Vehicle Type",
                value = vehicleType
            )
            
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            
            ProfileInfoItem(
                icon = Icons.Default.Info,
                label = "Model",
                value = vehicleModel
            )
            
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            
            ProfileInfoItem(
                icon = Icons.Default.ShoppingCart,
                label = "Capacity",
                value = vehicleCapacity
            )
        }
    }
}

@Composable
fun StatisticsSection(
    tripsCompleted: Int,
    totalEarnings: String,
    averageRating: Float
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Statistics",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatItem(
                    value = tripsCompleted.toString(),
                    label = "Trips Completed",
                    modifier = Modifier.weight(1f)
                )
                
                StatItem(
                    value = totalEarnings,
                    label = "Total Earnings",
                    modifier = Modifier.weight(1f)
                )
                
                StatItem(
                    value = String.format("%.1f", averageRating),
                    label = "Avg. Rating",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun ProfileInfoItem(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium
            )
            
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun StatItem(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DriverProfileScreenPreview() {
    INLSTheme {
        DriverProfileScreen(navController = rememberNavController())
    }
}
