package com.inls.ui.screens.driver

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.inls.R
import com.inls.ui.navigation.NavRoutes
import com.inls.ui.theme.INLSTheme

/**
 * Driver Home Screen
 * 
 * This is the main screen for the driver role, displaying:
 * - Welcome banner with profile picture
 * - KYC status badge
 * - Current assigned trip card
 * - Quick action buttons
 */
@Composable
fun DriverHomeScreen(
    navController: NavController,
    viewModel: DriverHomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Scaffold(
        topBar = {
            SmallTopAppBar(
                title = { Text("INLS Driver") },
                actions = {
                    // Notification bell with badge
                    IconButton(onClick = { navController.navigate(NavRoutes.DriverNotifications.route) }) {
                        BadgedBox(
                            badge = {
                                if (uiState.unreadNotificationsCount > 0) {
                                    Badge { Text(uiState.unreadNotificationsCount.toString()) }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notifications"
                            )
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        DriverHomeContent(
            modifier = Modifier.padding(paddingValues),
            uiState = uiState,
            onProfileClick = { navController.navigate(NavRoutes.DriverProfile.route) },
            onViewTripDetailsClick = { tripId ->
                navController.navigate(NavRoutes.TripDetails.route.replace("{tripId}", tripId))
            },
            onAssignedTripsClick = { navController.navigate(NavRoutes.AssignedTrips.route) },
            onEarningsClick = { navController.navigate(NavRoutes.DriverEarnings.route) },
            onKycUploadClick = { navController.navigate(NavRoutes.DriverKycUpload.route) },
            onSupportClick = { navController.navigate(NavRoutes.DriverSupport.route) }
        )
    }
}

@Composable
fun DriverHomeContent(
    modifier: Modifier = Modifier,
    uiState: DriverHomeUiState,
    onProfileClick: () -> Unit,
    onViewTripDetailsClick: (String) -> Unit,
    onAssignedTripsClick: () -> Unit,
    onEarningsClick: () -> Unit,
    onKycUploadClick: () -> Unit,
    onSupportClick: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Banner with Profile Picture
        WelcomeBanner(
            driverName = uiState.driverName,
            profilePictureUrl = uiState.profilePictureUrl,
            onProfileClick = onProfileClick
        )
        
        // KYC Badge
        KycStatusBadge(
            kycStatus = uiState.kycStatus,
            onKycUploadClick = onKycUploadClick
        )
        
        // Current Trip Card
        if (uiState.hasAssignedTrip) {
            CurrentTripCard(
                tripId = uiState.currentTripId,
                route = "${uiState.tripStartLocation} → ${uiState.tripEndLocation}",
                startTime = uiState.tripStartTime,
                vehicleNumber = uiState.vehicleNumber,
                onViewDetailsClick = { onViewTripDetailsClick(uiState.currentTripId) }
            )
        } else {
            NoTripsCard()
        }
        
        // Quick Actions
        Text(
            text = "Quick Actions",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        
        QuickActionsGrid(
            onAssignedTripsClick = onAssignedTripsClick,
            onEarningsClick = onEarningsClick,
            onKycUploadClick = onKycUploadClick,
            onSupportClick = onSupportClick
        )
    }
}

@Composable
fun WelcomeBanner(
    driverName: String,
    profilePictureUrl: String?,
    onProfileClick: () -> Unit
) {
    // Determine the display name and initials
    val (displayName, initials) = remember(driverName) {
        val name = driverName.ifBlank { "Driver" }
        val initials = when {
            name.isBlank() -> "D"
            name.contains(" ") -> name.split(" ").take(2).joinToString("") { it.firstOrNull()?.toString() ?: "" }
            else -> name.take(2).uppercase()
        }.take(2) // Take max 2 characters for the initials
        name to initials
    }
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Profile Picture
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .clickable { onProfileClick() },
            contentAlignment = Alignment.Center
        ) {
            if (profilePictureUrl != null) {
                // In a real app, you would use a library like Coil to load the image
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
                    contentDescription = "Profile Picture",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(
                    text = initials.ifEmpty { "D" },
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        
        // Welcome Text
        Column {
            Text(
                text = "Hello,",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = displayName,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun KycStatusBadge(
    kycStatus: String,
    onKycUploadClick: () -> Unit
) {
    val (backgroundColor, textColor) = when (kycStatus) {
        "approved" -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        "rejected" -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
        else -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onKycUploadClick() },
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "KYC Status",
                    style = MaterialTheme.typography.titleMedium,
                    color = textColor
                )
                
                Text(
                    text = when (kycStatus) {
                        "approved" -> "Approved"
                        "rejected" -> "Rejected - Action Required"
                        else -> "Pending Verification"
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = textColor
                )
            }
            
            if (kycStatus != "approved") {
                Button(
                    onClick = onKycUploadClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (kycStatus == "rejected") 
                            MaterialTheme.colorScheme.error 
                        else 
                            MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(
                        text = if (kycStatus == "rejected") "Re-Upload" else "Complete KYC"
                    )
                }
            }
        }
    }
}

@Composable
fun CurrentTripCard(
    tripId: String,
    route: String,
    startTime: String,
    vehicleNumber: String,
    onViewDetailsClick: () -> Unit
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
                text = "Your Assigned Trip",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Trip ID:",
                    style = MaterialTheme.typography.bodyMedium
                )
                
                Text(
                    text = tripId,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Route:",
                    style = MaterialTheme.typography.bodyMedium
                )
                
                Text(
                    text = route,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Start Time:",
                    style = MaterialTheme.typography.bodyMedium
                )
                
                Text(
                    text = startTime,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Vehicle Number:",
                    style = MaterialTheme.typography.bodyMedium
                )
                
                Text(
                    text = vehicleNumber,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = onViewDetailsClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("View Trip Details")
            }
        }
    }
}

@Composable
fun NoTripsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "No Trips Assigned",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "You don't have any trips assigned at the moment. Check back later or contact your union admin.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun QuickActionsGrid(
    onAssignedTripsClick: () -> Unit,
    onEarningsClick: () -> Unit,
    onKycUploadClick: () -> Unit,
    onSupportClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        QuickActionItem(
            icon = R.drawable.ic_launcher_foreground, // Replace with actual icons
            label = "Assigned Trips",
            onClick = onAssignedTripsClick,
            modifier = Modifier.weight(1f)
        )
        
        QuickActionItem(
            icon = R.drawable.ic_launcher_foreground, // Replace with actual icons
            label = "My Earnings",
            onClick = onEarningsClick,
            modifier = Modifier.weight(1f)
        )
    }
    
    Spacer(modifier = Modifier.height(8.dp))
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        QuickActionItem(
            icon = R.drawable.ic_launcher_foreground, // Replace with actual icons
            label = "KYC Upload",
            onClick = onKycUploadClick,
            modifier = Modifier.weight(1f)
        )
        
        QuickActionItem(
            icon = R.drawable.ic_launcher_foreground, // Replace with actual icons
            label = "Support",
            onClick = onSupportClick,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun QuickActionItem(
    icon: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(8.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = label,
            modifier = Modifier
                .size(48.dp)
                .padding(8.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DriverHomeScreenPreview() {
    INLSTheme {
        DriverHomeScreen(navController = rememberNavController())
    }
}