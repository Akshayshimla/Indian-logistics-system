package com.inls.ui.screens.superadmin

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.inls.ui.components.dashboard.AdvancedTopAppBar
import com.inls.ui.components.dashboard.AnimatedDataCard
import com.inls.ui.components.dashboard.AnimatedStatsBar
import com.inls.ui.components.dashboard.ShimmerLoadingGrid
import com.inls.ui.components.dashboard.TopAppBarAction
import com.inls.ui.components.dashboard.TopAppBarStatus
import com.inls.ui.theme.INLSTheme
import com.inls.ui.viewmodels.SuperAdminViewModel
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

/**
 * PlatformAnalyticsScreen displays key metrics and analytics data for the platform.
 * Enhanced with modern UI components and Material 3 design system.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlatformAnalyticsScreen(
    navController: NavController,
    viewModel: SuperAdminViewModel = hiltViewModel()
) {
    val totalUnions by viewModel.totalUnions.collectAsState()
    val activeTrips by viewModel.activeTrips.collectAsState()
    val totalRevenue by viewModel.totalRevenue.collectAsState()
    val openDisputes by viewModel.openDisputes.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    // Mock data for charts and analytics
    val monthlyRevenue = remember {
        listOf(45000.0, 52000.0, 48000.0, 60000.0, 75000.0, 85000.0)
    }
    
    val tripsByRegion = remember {
        mapOf(
            "Delhi" to 120,
            "Mumbai" to 95,
            "Bangalore" to 85,
            "Chennai" to 65,
            "Kolkata" to 55
        )
    }
    
    val userGrowth = remember {
        listOf(1200, 1450, 1800, 2100, 2350, 2600)
    }
    
    // Time period selection state
    var selectedTimePeriod by remember { mutableStateOf("Last 6 Months") }
    var showTimePeriodMenu by remember { mutableStateOf(false) }
    
    // Load analytics data when the screen is first displayed
    LaunchedEffect(key1 = Unit) {
        viewModel.loadDashboardMetrics()
    }
    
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
    
    // Create scroll behavior for the top app bar
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            AdvancedTopAppBar(
                title = "Platform Analytics",
                subtitle = "Performance metrics and insights",
                navigationIcon = Icons.Default.ArrowBack,
                onNavigationClick = { navController.popBackStack() },
                actions = listOf(
                    TopAppBarAction(
                        icon = Icons.Outlined.DateRange,
                        label = "Date Range",
                        onClick = { /* Show date range picker */ }
                    ),
                    TopAppBarAction(
                        icon = Icons.Outlined.Download,
                        label = "Export",
                        onClick = { /* Export analytics data */ }
                    ),
                    TopAppBarAction(
                        icon = Icons.Outlined.Refresh,
                        label = "Refresh",
                        onClick = { 
                            scope.launch {
                                viewModel.loadDashboardMetrics()
                                snackBarHostState.showSnackbar("Analytics data refreshed")
                            }
                        },
                        isPrimary = true
                    )
                ),
                statusIndicator = TopAppBarStatus(
                    text = "Last updated: ${getCurrentTimeFormatted()}",
                    type = "info"
                ),
                useGradientBackground = true,
                useAnimatedBackground = true
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackBarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Main content
            AnimatedVisibility(
                visible = !isLoading,
                enter = fadeIn(animationSpec = tween(durationMillis = 500)),
                exit = fadeOut(animationSpec = tween(durationMillis = 300))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Time Period Selector
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Analytics Overview",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        
                        Box {
                            OutlinedButton(
                                onClick = { showTimePeriodMenu = true },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Text(selectedTimePeriod)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = null
                                )
                            }
                            
                            DropdownMenu(
                                expanded = showTimePeriodMenu,
                                onDismissRequest = { showTimePeriodMenu = false }
                            ) {
                                listOf("Last 7 Days", "Last 30 Days", "Last 3 Months", "Last 6 Months", "Last Year").forEach { period ->
                                    DropdownMenuItem(
                                        text = { Text(period) },
                                        onClick = {
                                            selectedTimePeriod = period
                                            showTimePeriodMenu = false
                                            // TODO: Implement filtering by time period
                                        }
                                    )
                                }
                            }
                        }
                    }
                    
                    // Key Metrics Cards using AnimatedDataCard
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        AnimatedDataCard(
                            title = "Total Unions",
                            value = totalUnions.toString(),
                            icon = Icons.Default.Business,
                            gradientColors = listOf(
                                Color(0xFF6200EA),
                                Color(0xFF9D46FF)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        
                        AnimatedDataCard(
                            title = "Active Trips",
                            value = activeTrips.toString(),
                            icon = Icons.Default.DirectionsCar,
                            gradientColors = listOf(
                                Color(0xFF00BFA5),
                                Color(0xFF64FFDA)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        AnimatedDataCard(
                            title = "Monthly Revenue",
                            value = formatCurrency(totalRevenue),
                            icon = Icons.Default.AttachMoney,
                            gradientColors = listOf(
                                Color(0xFFF57C00),
                                Color(0xFFFFB74D)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        
                        AnimatedDataCard(
                            title = "Open Disputes",
                            value = openDisputes.toString(),
                            icon = Icons.Default.Warning,
                            gradientColors = listOf(
                                Color(0xFFD32F2F),
                                Color(0xFFFF5252)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Revenue Chart with enhanced Card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 2.dp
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
                                Text(
                                    text = "Revenue Trend",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                
                                FilledTonalIconButton(
                                    onClick = { /* TODO: Show detailed revenue report */ },
                                    modifier = Modifier.size(36.dp),
                                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MoreVert,
                                        contentDescription = "More Options",
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            // Enhanced bar chart representation using AnimatedStatsBar
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                val maxRevenue = monthlyRevenue.maxOrNull() ?: 1.0
                                
                                monthlyRevenue.forEachIndexed { index, value ->
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = formatCurrencyCompact(value),
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        
                                        Spacer(modifier = Modifier.height(4.dp))
                                        
                                        AnimatedStatsBar(
                                            height = (value / maxRevenue * 150).dp,
                                            width = 24.dp,
                                            backgroundColor = MaterialTheme.colorScheme.primary,
                                            animationDuration = 1000 + (index * 100)
                                        )
                                        
                                        Spacer(modifier = Modifier.height(8.dp))
                                        
                                        Text(
                                            text = getMonthName(index),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Trips by Region with enhanced Card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 2.dp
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
                                Text(
                                    text = "Trips by Region",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                
                                FilledTonalIconButton(
                                    onClick = { /* TODO: Show detailed region report */ },
                                    modifier = Modifier.size(36.dp),
                                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Map,
                                        contentDescription = "View Map",
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            // Enhanced horizontal bar chart
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                val maxTrips = tripsByRegion.values.maxOrNull() ?: 1
                                
                                tripsByRegion.forEach { (region, trips) ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = region,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.width(80.dp)
                                        )
                                        
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(28.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(28.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                            )
                                            
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(trips.toFloat() / maxTrips.coerceAtLeast(1))
                                                    .height(28.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(
                                                        brush = Brush.horizontalGradient(
                                                            colors = listOf(
                                                                MaterialTheme.colorScheme.secondary,
                                                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f)
                                                            )
                                                        )
                                                    )
                                            ) {
                                                Box(
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentAlignment = Alignment.CenterEnd
                                                ) {
                                                    Text(
                                                        text = trips.toString(),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSecondary,
                                                        modifier = Modifier.padding(end = 8.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // User Growth with enhanced Card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 2.dp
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
                                Text(
                                    text = "User Growth",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                
                                FilledTonalIconButton(
                                    onClick = { /* TODO: Show detailed user analytics */ },
                                    modifier = Modifier.size(36.dp),
                                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PeopleAlt,
                                        contentDescription = "User Analytics",
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            // Enhanced line chart representation using AnimatedStatsBar
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                val maxUsers = userGrowth.maxOrNull() ?: 1
                                
                                userGrowth.forEachIndexed { index, value ->
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = value.toString(),
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        
                                        Spacer(modifier = Modifier.height(4.dp))
                                        
                                        AnimatedStatsBar(
                                            height = (value / maxUsers * 150).dp,
                                            width = 24.dp,
                                            backgroundColor = MaterialTheme.colorScheme.tertiary,
                                            animationDuration = 1000 + (index * 100)
                                        )
                                        
                                        Spacer(modifier = Modifier.height(8.dp))
                                        
                                        Text(
                                            text = getMonthName(index),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Action buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Button(
                            onClick = { /* TODO: Generate full report */ },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Export Report")
                        }
                        
                        OutlinedButton(
                            onClick = { /* TODO: Share analytics */ },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Share")
                        }
                    }
                }
            }
            
            // Loading state
            AnimatedVisibility(
                visible = isLoading,
                enter = fadeIn(animationSpec = tween(durationMillis = 300)),
                exit = fadeOut(animationSpec = tween(durationMillis = 300))
            ) {
                ShimmerLoadingGrid(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                )
            }
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

// Helper function to format currency
private fun formatCurrency(amount: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    format.maximumFractionDigits = 0
    return format.format(amount)
}

// Helper function to format currency in compact form
private fun formatCurrencyCompact(amount: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    format.maximumFractionDigits = 0
    
    return when {
        amount >= 100000 -> "₹${(amount / 100000).toInt()}L"
        amount >= 1000 -> "₹${(amount / 1000).toInt()}K"
        else -> format.format(amount)
    }
}

// Helper function to get month name from index
private fun getMonthName(index: Int): String {
    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val currentMonth = Calendar.getInstance().get(Calendar.MONTH)
    val monthIndex = (currentMonth - 5 + index) % 12
    return months[if (monthIndex < 0) monthIndex + 12 else monthIndex]
}

// Helper function to get current time formatted for display
@Composable
private fun getCurrentTimeFormatted(): String {
    val calendar = Calendar.getInstance()
    val dateFormat = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
    return dateFormat.format(calendar.time)
}

@Preview(showBackground = true)
@Composable
fun PlatformAnalyticsScreenPreview() {
    INLSTheme {
        PlatformAnalyticsScreen(navController = rememberNavController())
    }
}
