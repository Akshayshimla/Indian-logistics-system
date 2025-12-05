package com.inls.ui.screens.superadmin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Pending
import androidx.compose.material.icons.filled.PeopleAlt
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.inls.ui.components.dashboard.Action
import com.inls.ui.components.dashboard.ActionGroup
import com.inls.ui.components.dashboard.AdvancedQuickActionsMenu
import com.inls.ui.components.dashboard.AdvancedTopAppBar
import com.inls.ui.components.dashboard.AnimatedCircularProgressIndicator
import com.inls.ui.components.dashboard.AnimatedDataCard
import com.inls.ui.components.dashboard.AnimatedStatsBar
import com.inls.ui.components.dashboard.Badge
import com.inls.ui.components.dashboard.ShimmerLoadingGrid
import com.inls.ui.components.dashboard.TopAppBarAction
import com.inls.ui.components.dashboard.TopAppBarStatus
import com.inls.ui.navigation.NavRoutes
import com.inls.ui.theme.INLSTheme
import com.inls.ui.viewmodels.SuperAdminViewModel
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

/**
 * SuperAdminDashboardScreen displays high-level platform stats and quick access to critical modules.
 * Enhanced with modern UI components and animations.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuperAdminDashboardScreen(
    navController: NavController,
    viewModel: SuperAdminViewModel = hiltViewModel()
) {
    val totalUnions by viewModel.totalUnions.collectAsState()
    val activeTrips by viewModel.activeTrips.collectAsState()
    val totalRevenue by viewModel.totalRevenue.collectAsState()
    val openDisputes by viewModel.openDisputes.collectAsState()
    val pendingUnionApprovals by viewModel.pendingUnionApprovals.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    // Load dashboard metrics when the screen is first displayed
    LaunchedEffect(key1 = Unit) {
        // Seed SuperAdmin data first, then load dashboard metrics
        viewModel.seedSuperAdminData()
        viewModel.loadDashboardMetrics()
    }
    
    // Show error message if there is one
    LaunchedEffect(key1 = error) {
        error?.let {
            scope.launch {
                snackbarHostState.showSnackbar(
                    message = it,
                    actionLabel = "Dismiss"
                )
                viewModel.clearError()
            }
        }
    }
    
    Scaffold(
        topBar = {
            AdvancedTopAppBar(
                title = "INLS Super Admin",
                subtitle = "Dashboard Overview",
                navigationIcon = Icons.Default.Menu,
                onNavigationClick = { /* Open drawer or menu */ },
                actions = listOf(
                    TopAppBarAction(
                        icon = Icons.Outlined.Notifications,
                        label = "Notifications",
                        onClick = { /* Show notifications */ },
                        badgeCount = openDisputes.takeIf { it > 0 } ?: 0
                    ),
                    TopAppBarAction(
                        icon = Icons.Outlined.Refresh,
                        label = "Refresh Data",
                        onClick = { 
                            scope.launch {
                                viewModel.loadDashboardMetrics()
                                snackbarHostState.showSnackbar("Dashboard refreshed")
                            }
                        }
                    ),
                    TopAppBarAction(
                        icon = Icons.Default.Settings,
                        label = "Settings",
                        onClick = { navController.navigate(NavRoutes.SuperAdminSettings.route) },
                        isPrimary = true
                    )
                ),
                statusIndicator = TopAppBarStatus(
                    text = "System Online",
                    type = "success"
                ),
                useGradientBackground = true,
                useAnimatedBackground = true
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = true,
                    onClick = { /* Already on dashboard */ },
                    icon = { 
                        Icon(Icons.Filled.Dashboard, contentDescription = "Dashboard") 
                    },
                    label = { Text("Dashboard") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate(NavRoutes.ManageUnions.route) },
                    icon = { 
                        Icon(Icons.Filled.Business, contentDescription = "Unions") 
                    },
                    label = { Text("Unions") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate(NavRoutes.DisputeCenter.route) },
                    icon = { 
                        Icon(Icons.Filled.Gavel, contentDescription = "Disputes") 
                    },
                    label = { Text("Disputes") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate(NavRoutes.SuperAdminSettings.route) },
                    icon = { 
                        Icon(Icons.Filled.Settings, contentDescription = "Settings") 
                    },
                    label = { Text("Settings") }
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(NavRoutes.CreateUnion.route) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create Union")
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (isLoading) {
                ShimmerLoadingGrid(itemCount = 4)
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Summary Cards with animations
                    Text(
                        text = "Platform Overview",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        AnimatedDataCard(
                            title = "Total Unions",
                            value = totalUnions.toString(),
                            icon = Icons.Default.Business,
                            gradientColors = listOf(Color(0xFF6200EA), Color(0xFF9C27B0)),
                            modifier = Modifier.weight(1f),
                            onClick = {
                                navController.navigate(NavRoutes.ManageUnions.route)
                            },
                            detailContent = {
                                Column {
                                    Text(
                                        "Active unions across India",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    AnimatedStatsBar(
                                        label = "Approval Rate",
                                        value = 85f,
                                        maxValue = 100f,
                                        gradientColors = listOf(Color(0xFF6200EA), Color(0xFF9C27B0))
                                    )
                                }
                            }
                        )
                        
                        AnimatedDataCard(
                            title = "Active Trips",
                            value = activeTrips.toString(),
                            icon = Icons.Default.DirectionsCar,
                            gradientColors = listOf(Color(0xFF00BFA5), Color(0xFF00796B)),
                            modifier = Modifier.weight(1f),
                            onClick = {
                                navController.navigate(NavRoutes.ActiveTrips.route)
                            },
                            detailContent = {
                                Column {
                                    Text(
                                        "Currently in transit",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    AnimatedStatsBar(
                                        label = "On-time Rate",
                                        value = 92f,
                                        maxValue = 100f,
                                        gradientColors = listOf(Color(0xFF00BFA5), Color(0xFF00796B))
                                    )
                                }
                            }
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        AnimatedDataCard(
                            title = "Revenue (Month)",
                            value = formatCurrency(totalRevenue),
                            icon = Icons.Default.AttachMoney,
                            gradientColors = listOf(Color(0xFFF57C00), Color(0xFFFFB300)),
                            modifier = Modifier.weight(1f),
                            onClick = {
                                navController.navigate(NavRoutes.PlatformAnalytics.route)
                            },
                            detailContent = {
                                Column {
                                    Text(
                                        "Monthly platform revenue",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    AnimatedStatsBar(
                                        label = "Growth Rate",
                                        value = 12.5f,
                                        maxValue = 20f,
                                        gradientColors = listOf(Color(0xFFF57C00), Color(0xFFFFB300))
                                    )
                                }
                            }
                        )
                        
                        AnimatedDataCard(
                            title = "Open Disputes",
                            value = openDisputes.toString(),
                            icon = Icons.Default.Warning,
                            gradientColors = listOf(Color(0xFFD32F2F), Color(0xFFFF5722)),
                            modifier = Modifier.weight(1f),
                            onClick = {
                                navController.navigate(NavRoutes.DisputeCenter.route)
                            },
                            detailContent = {
                                Column {
                                    Text(
                                        "Pending resolution",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    AnimatedStatsBar(
                                        label = "Resolution Rate",
                                        value = 78f,
                                        maxValue = 100f,
                                        gradientColors = listOf(Color(0xFFD32F2F), Color(0xFFFF5722))
                                    )
                                }
                            }
                        )
                    }
                    
                    // System Health with circular progress
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "System Health",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    
                    EnhancedSystemHealthCard()
                    
                    // Advanced Quick Actions Menu
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    AdvancedQuickActionsMenu(
                        actionGroups = listOf(
                            ActionGroup(
                                id = "unions",
                                title = "Manage Unions",
                                description = "View, approve, or suspend truck unions",
                                icon = Icons.Default.Groups,
                                gradientColors = listOf(Color(0xFF1976D2), Color(0xFF64B5F6)),
                                badgeCount = pendingUnionApprovals,
                                actions = listOf(
                                    Action(
                                        id = "view_unions",
                                        title = "View All Unions",
                                        subtitle = "Manage existing unions",
                                        icon = Icons.Default.List,
                                        onClick = { navController.navigate(NavRoutes.ManageUnions.route) }
                                    ),
                                    Action(
                                        id = "create_union",
                                        title = "Create New Union",
                                        subtitle = "Register a new truck union",
                                        icon = Icons.Default.Add,
                                        onClick = { navController.navigate(NavRoutes.CreateUnion.route) }
                                    ),
                                    Action(
                                        id = "pending_approvals",
                                        title = "Pending Approvals",
                                        subtitle = "$pendingUnionApprovals unions awaiting approval",
                                        icon = Icons.Default.Pending,
                                        onClick = { 
                                            navController.navigate(NavRoutes.ManageUnions.route + "?filter=pending") 
                                        },
                                        badge = if (pendingUnionApprovals > 0) Badge(
                                            text = pendingUnionApprovals.toString(),
                                            color = Color(0xFFF57C00)
                                        ) else null
                                    )
                                ),
                                viewAllAction = { navController.navigate(NavRoutes.ManageUnions.route) }
                            ),
                            ActionGroup(
                                id = "disputes",
                                title = "Dispute Center",
                                description = "Handle customer and driver complaints",
                                icon = Icons.Default.Gavel,
                                gradientColors = listOf(Color(0xFF7B1FA2), Color(0xFFBA68C8)),
                                badgeCount = openDisputes,
                                actions = listOf(
                                    Action(
                                        id = "open_disputes",
                                        title = "View Open Disputes",
                                        subtitle = "Requires immediate attention",
                                        icon = Icons.Default.Warning,
                                        onClick = { navController.navigate(NavRoutes.DisputeCenter.route + "?filter=open") },
                                        badge = if (openDisputes > 0) Badge(
                                            text = openDisputes.toString(),
                                            color = Color(0xFFD32F2F)
                                        ) else null
                                    ),
                                    Action(
                                        id = "in_progress_disputes",
                                        title = "In Progress Disputes",
                                        subtitle = "Currently being handled",
                                        icon = Icons.Default.Pending,
                                        onClick = { navController.navigate(NavRoutes.DisputeCenter.route + "?filter=in_progress") }
                                    ),
                                    Action(
                                        id = "resolved_disputes",
                                        title = "Resolved Disputes",
                                        subtitle = "Previously handled cases",
                                        icon = Icons.Default.CheckCircle,
                                        onClick = { navController.navigate(NavRoutes.DisputeCenter.route + "?filter=resolved") }
                                    )
                                ),
                                viewAllAction = { navController.navigate(NavRoutes.DisputeCenter.route) }
                            ),
                            ActionGroup(
                                id = "analytics",
                                title = "Platform Analytics",
                                description = "View detailed platform performance metrics",
                                icon = Icons.Default.BarChart,
                                gradientColors = listOf(Color(0xFF00796B), Color(0xFF4DB6AC)),
                                actions = listOf(
                                    Action(
                                        id = "revenue_analytics",
                                        title = "Revenue Analytics",
                                        subtitle = "Financial performance metrics",
                                        icon = Icons.Default.AttachMoney,
                                        onClick = { navController.navigate(NavRoutes.PlatformAnalytics.route + "?tab=revenue") }
                                    ),
                                    Action(
                                        id = "user_analytics",
                                        title = "User Analytics",
                                        subtitle = "User growth and engagement",
                                        icon = Icons.Default.PeopleAlt,
                                        onClick = { navController.navigate(NavRoutes.PlatformAnalytics.route + "?tab=users") }
                                    ),
                                    Action(
                                        id = "trip_analytics",
                                        title = "Trip Analytics",
                                        subtitle = "Shipment and delivery metrics",
                                        icon = Icons.Default.DirectionsCar,
                                        onClick = { navController.navigate(NavRoutes.PlatformAnalytics.route + "?tab=trips") }
                                    )
                                ),
                                viewAllAction = { navController.navigate(NavRoutes.PlatformAnalytics.route) }
                            ),
                            ActionGroup(
                                id = "rbac",
                                title = "RBAC Management",
                                description = "Manage roles and permissions",
                                icon = Icons.Default.Security,
                                gradientColors = listOf(Color(0xFF0097A7), Color(0xFF4DD0E1)),
                                rotateIconWhenExpanded = true,
                                actions = listOf(
                                    Action(
                                        id = "manage_roles",
                                        title = "Manage Roles",
                                        subtitle = "Create and modify user roles",
                                        icon = Icons.Default.SupervisorAccount,
                                        onClick = { navController.navigate(NavRoutes.RbacManagement.route + "?tab=roles") }
                                    ),
                                    Action(
                                        id = "manage_permissions",
                                        title = "Manage Permissions",
                                        subtitle = "Configure access permissions",
                                        icon = Icons.Default.Lock,
                                        onClick = { navController.navigate(NavRoutes.RbacManagement.route + "?tab=permissions") }
                                    ),
                                    Action(
                                        id = "role_assignments",
                                        title = "Role Assignments",
                                        subtitle = "Assign roles to users",
                                        icon = Icons.Default.PersonAdd,
                                        onClick = { navController.navigate(NavRoutes.RbacManagement.route + "?tab=assignments") }
                                    )
                                ),
                                viewAllAction = { navController.navigate(NavRoutes.RbacManagement.route) }
                            )
                        )
                    )
                    
                    // Development tools (for development only)
                    Spacer(modifier = Modifier.height(24.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Development Tools",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            
                            Button(
                                onClick = { viewModel.initializeMockData() },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DataObject,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Initialize Mock Data")
                            }
                            
                            Button(
                                onClick = { viewModel.seedSuperAdminData() },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Storage,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Seed SuperAdmin Data")
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(80.dp)) // Extra space for FAB
                }
            }
        }
    }
}

@Composable
fun EnhancedSystemHealthCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF4CAF50))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "All Systems Operational",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    
                    Text(
                        text = "Last updated: 2 minutes ago",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                
                TextButton(onClick = { /* Refresh health status */ }) {
                    Text("Refresh")
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AnimatedCircularProgressIndicator(
                        progress = 0.98f,
                        size = 100.dp,
                        foregroundIndicatorColor = Color(0xFF4CAF50),
                        dataValueSuffix = "%"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "API Status",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
                
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AnimatedCircularProgressIndicator(
                        progress = 0.92f,
                        size = 100.dp,
                        foregroundIndicatorColor = Color(0xFF2196F3),
                        dataValueSuffix = "%"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Database",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
                
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AnimatedCircularProgressIndicator(
                        progress = 0.85f,
                        size = 100.dp,
                        foregroundIndicatorColor = Color(0xFFFFC107),
                        dataValueSuffix = "%"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Storage",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // System metrics
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AnimatedStatsBar(
                    label = "API Response Time",
                    value = 120f,
                    maxValue = 500f,
                    gradientColors = listOf(Color(0xFF4CAF50), Color(0xFF8BC34A))
                )
                
                AnimatedStatsBar(
                    label = "Database Load",
                    value = 45f,
                    maxValue = 100f,
                    gradientColors = listOf(Color(0xFF2196F3), Color(0xFF03A9F4))
                )
                
                AnimatedStatsBar(
                    label = "Storage Usage",
                    value = 68f,
                    maxValue = 100f,
                    gradientColors = listOf(Color(0xFFFFC107), Color(0xFFFFEB3B))
                )
            }
        }
    }
}

// Helper function to format currency
private fun formatCurrency(amount: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    return format.format(amount)
}

@Preview(showBackground = true)
@Composable
fun SuperAdminDashboardScreenPreview() {
    INLSTheme {
        SuperAdminDashboardScreen(rememberNavController())
    }
}
