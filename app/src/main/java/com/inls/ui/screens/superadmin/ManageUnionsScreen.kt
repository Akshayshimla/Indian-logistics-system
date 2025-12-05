package com.inls.ui.screens.superadmin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.inls.data.local.db.entity.UnionEntity
import com.inls.ui.components.dashboard.AdvancedTopAppBar
import com.inls.ui.components.dashboard.AdvancedUnionCard
import com.inls.ui.components.dashboard.AnimatedDataCard
import com.inls.ui.components.dashboard.ShimmerLoadingGrid
import com.inls.ui.components.dashboard.TopAppBarAction
import com.inls.ui.components.dashboard.TopAppBarStatus
import com.inls.ui.theme.INLSTheme
import com.inls.ui.viewmodels.SuperAdminViewModel
import com.inls.utils.StringUtils
import com.inls.utils.StringUtils.capitalizeWords
import com.inls.util.formatDate
import kotlinx.coroutines.launch

/**
 * ManageUnionsScreen allows Super Admins to view, approve, deactivate, or delete truck unions.
 * Enhanced with modern UI components and animations.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageUnionsScreen(
    navController: NavController,
    viewModel: SuperAdminViewModel = hiltViewModel()
) {
    val unions by viewModel.filteredUnions.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("all") }
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    var unionToDelete by remember { mutableStateOf<UnionEntity?>(null) }
    var selectedUnion by remember { mutableStateOf<UnionEntity?>(null) }
    var showUnionDetails by remember { mutableStateOf(false) }

    // Load unions when the screen is first displayed
    LaunchedEffect(key1 = Unit) {
        viewModel.loadAllUnions()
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

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            AdvancedTopAppBar(
                title = "Manage Unions",
                subtitle = "Approve and manage registered unions",
                navigationIcon = Icons.Default.ArrowBack,
                onNavigationClick = { navController.popBackStack() },
                actions = listOf(
                    TopAppBarAction(
                        icon = Icons.Outlined.FilterList,
                        label = "Filter",
                        onClick = { /* Toggle filter options */ }
                    ),
                    TopAppBarAction(
                        icon = Icons.Outlined.Refresh,
                        label = "Refresh",
                        onClick = {
                            scope.launch {
                                viewModel.loadAllUnions()
                                snackBarHostState.showSnackbar("Refreshing unions data...")
                            }
                        }
                    ),
                    TopAppBarAction(
                        icon = Icons.Outlined.Add,
                        label = "Add Union",
                        onClick = { /* Add union dialog */ },
                        isPrimary = true
                    )
                ),
                statusIndicator = TopAppBarStatus(
                    text = "${unions.size} Unions",
                    type = if (unions.isNotEmpty()) "success" else "warning"
                ),
                useGradientBackground = true,
                useAnimatedBackground = true,
                scrollBehavior = scrollBehavior
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackBarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    viewModel.searchUnions(it)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Search by union name or ID") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search"
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                searchQuery = ""
                                viewModel.loadAllUnions()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear"
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )

            // Filter Tabs
            ScrollableTabRow(
                selectedTabIndex = when (selectedFilter) {
                    "all" -> 0
                    "pending" -> 1
                    "approved" -> 2
                    "suspended" -> 3
                    else -> 0
                },
                edgePadding = 0.dp,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                divider = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                Tab(
                    selected = selectedFilter == "all",
                    onClick = {
                        selectedFilter = "all"
                        viewModel.filterUnionsByStatus(null)
                    },
                    text = { Text("All") }
                )
                Tab(
                    selected = selectedFilter == "pending",
                    onClick = {
                        selectedFilter = "pending"
                        viewModel.filterUnionsByStatus("pending")
                    },
                    text = { Text("Pending") }
                )
                Tab(
                    selected = selectedFilter == "approved",
                    onClick = {
                        selectedFilter = "approved"
                        viewModel.filterUnionsByStatus("approved")
                    },
                    text = { Text("Active") }
                )
                Tab(
                    selected = selectedFilter == "suspended",
                    onClick = {
                        selectedFilter = "suspended"
                        viewModel.filterUnionsByStatus("suspended")
                    },
                    text = { Text("Suspended") }
                )
            }

            // This is the key fix - wrap the LazyColumn in a Box with weight(1f)
            // and ensure the LazyColumn has fillMaxSize()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f) // Take all available space
            ) {
                if (isLoading) {
                    ShimmerLoadingGrid(
                        itemCount = 5,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    )
                } else if (unions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .height(200.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.SearchOff,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No unions found",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    // IMPORTANT: The key fix is to use LazyColumn with fillMaxSize() inside a Box with weight(1f)
                    // This ensures the LazyColumn is properly constrained and can scroll
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize(), // Fill the entire Box
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(
                            items = unions,
                            key = { it.unionId } // Use a stable key for better performance
                        ) { union ->
                            AdvancedUnionCard(
                                unionId = union.unionId,
                                name = union.name,
                                location = "${union.city}, ${union.state}",
                                memberCount = union.memberCount,
                                status = union.status,
                                logoUrl = union.logoUrl,
                                createdDate = formatDate(union.createdAt),
                                lastActiveDate = formatDate(
                                    union.lastActive ?: System.currentTimeMillis()
                                ),
                                activeTrips = union.activeTrips,
                                totalRevenue = union.totalRevenue,
                                onClick = { /* Toggle expansion handled internally */ },
                                onApprove = when (union.status) {
                                    "pending" -> {
                                        { viewModel.approveUnion(union.unionId) }
                                    }
                                    "suspended" -> {
                                        { viewModel.activateUnion(union.unionId) }
                                    }
                                    else -> null
                                },
                                onSuspend = if (union.status == "approved") {
                                    { viewModel.suspendUnion(union.unionId) }
                                } else null,
                                onViewDetails = {
                                    navController.navigate("union_details/${union.unionId}")
                                },
                                modifier = Modifier.animateItemPlacement()
                            )
                        }
                        
                        // Add extra space at the bottom for better scrolling experience
                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }

    // Delete Confirmation Dialog with enhanced styling
    if (showDeleteConfirmation && unionToDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text("Confirm Deletion") },
            text = {
                Text("Are you sure you want to delete ${unionToDelete?.name}? This action cannot be undone.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        unionToDelete?.let { union ->
                            viewModel.deleteUnion(
                                unionId = union.unionId,
                                onSuccess = {
                                    scope.launch {
                                        snackBarHostState.showSnackbar("Union deleted successfully")
                                    }
                                    showDeleteConfirmation = false
                                },
                                onError = { errorMsg ->
                                    scope.launch {
                                        snackBarHostState.showSnackbar(errorMsg)
                                    }
                                    showDeleteConfirmation = false
                                }
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showDeleteConfirmation = false }
                ) {
                    Text("Cancel")
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    // Union Details Dialog with enhanced styling using AnimatedDataCard
    if (showUnionDetails && selectedUnion != null) {
        Dialog(onDismissRequest = { showUnionDetails = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 6.dp
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    Text(
                        text = selectedUnion?.name ?: "",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Divider(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    // Union stats in AnimatedDataCards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        AnimatedDataCard(
                            title = "Members",
                            value = selectedUnion?.memberCount?.toString() ?: "0",
                            icon = Icons.Default.Group,
                            gradientColors = listOf(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier.weight(1f)
                        )

                        AnimatedDataCard(
                            title = "Active Trips",
                            value = selectedUnion?.activeTrips?.toString() ?: "0",
                            icon = Icons.Default.DirectionsCar,
                            gradientColors = listOf(
                                MaterialTheme.colorScheme.secondaryContainer,
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Union details
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DetailItem(
                                label = "Registration ID",
                                value = selectedUnion?.registrationId ?: ""
                            )
                            DetailItem(label = "Admin Name", value = selectedUnion?.adminName ?: "")
                            DetailItem(
                                label = "Contact",
                                value = selectedUnion?.contactNumber ?: ""
                            )
                            DetailItem(label = "Email", value = selectedUnion?.email ?: "")
                            DetailItem(label = "Region", value = selectedUnion?.region ?: "")
                            DetailItem(
                                label = "Status",
                                value = selectedUnion?.status?.capitalizeWords() ?: ""
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Action buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (selectedUnion?.status == "pending") {
                            Button(
                                onClick = {
                                    selectedUnion?.let { union ->
                                        viewModel.updateUnionStatus(
                                            unionId = union.unionId,
                                            status = "approved",
                                            onSuccess = {
                                                scope.launch {
                                                    snackBarHostState.showSnackbar("Union approved successfully")
                                                }
                                                showUnionDetails = false
                                            },
                                            onError = { errorMsg ->
                                                scope.launch {
                                                    snackBarHostState.showSnackbar(errorMsg)
                                                }
                                            }
                                        )
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Text("Approve")
                            }
                        }

                        if (selectedUnion?.status != "suspended") {
                            OutlinedButton(
                                onClick = {
                                    selectedUnion?.let { union ->
                                        viewModel.updateUnionStatus(
                                            unionId = union.unionId,
                                            status = "suspended",
                                            onSuccess = {
                                                scope.launch {
                                                    snackBarHostState.showSnackbar("Union suspended successfully")
                                                }
                                                showUnionDetails = false
                                            },
                                            onError = { errorMsg ->
                                                scope.launch {
                                                    snackBarHostState.showSnackbar(errorMsg)
                                                }
                                            }
                                        )
                                    }
                                },
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Text("Suspend")
                            }
                        }

                        TextButton(
                            onClick = { showUnionDetails = false }
                        ) {
                            Text("Close")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UnionStatusBadge(status: String) {
    val (backgroundColor, textColor) = when (status) {
        "approved" -> Pair(Color(0xFF4CAF50).copy(alpha = 0.2f), Color(0xFF1B5E20))
        "pending" -> Pair(Color(0xFFFFC107).copy(alpha = 0.2f), Color(0xFF795548))
        "suspended" -> Pair(Color(0xFFF44336).copy(alpha = 0.2f), Color(0xFFB71C1C))
        else -> Pair(Color.Gray.copy(alpha = 0.2f), Color.DarkGray)
    }
    
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Text(
            text = status.capitalizeWords(),
            style = MaterialTheme.typography.labelMedium,
            color = textColor
        )
    }
}

@Composable
private fun DetailItem(label: String, value: String) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ManageUnionsScreenPreview() {
    INLSTheme {
        Surface {
            // Preview implementation
        }
    }
}