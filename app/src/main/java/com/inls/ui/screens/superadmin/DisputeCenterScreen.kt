package com.inls.ui.screens.superadmin

import android.util.Log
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.inls.data.local.db.entity.DisputeEntity
import com.inls.ui.components.common.LoadingOverlay
import com.inls.ui.components.dashboard.AdvancedDisputeCard
import com.inls.ui.components.dashboard.AdvancedTopAppBar
import com.inls.ui.components.dashboard.TopAppBarAction
import com.inls.ui.components.dashboard.TopAppBarStatus
import com.inls.ui.theme.INLSTheme
import com.inls.ui.viewmodels.SuperAdminViewModel
import com.inls.utils.StringUtils.capitalizeWords
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * DisputeCenterScreen allows Super Admins to manage and resolve disputes on the platform.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DisputeCenterScreen(
    navController: NavController,
    viewModel: SuperAdminViewModel = hiltViewModel()
) {
    val disputes by viewModel.disputes.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("all") }
    var selectedDispute by remember { mutableStateOf<DisputeEntity?>(null) }
    var showDisputeDetails by remember { mutableStateOf(false) }
    var showResolveDialog by remember { mutableStateOf(false) }
    var resolutionText by remember { mutableStateOf("") }
    
    // Load disputes when the screen is first displayed
    LaunchedEffect(key1 = Unit) {
        viewModel.loadAllDisputes()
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
        topBar = {
            AdvancedTopAppBar(
                title = "Dispute Center",
                subtitle = "Manage and resolve platform disputes",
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
                                viewModel.loadAllDisputes()
                                snackBarHostState.showSnackbar("Refreshing disputes...")
                            }
                        }
                    ),
                    TopAppBarAction(
                        icon = Icons.Default.Add,
                        label = "Create Dispute",
                        onClick = { /* Create dispute dialog */ },
                        isPrimary = true
                    )
                ),
                statusIndicator = TopAppBarStatus(
                    text = "${disputes.filter { it.status == "open" }.size} Open Disputes",
                    type = if (disputes.any { it.status == "open" }) "warning" else "success"
                ),
                useGradientBackground = true,
                useAnimatedBackground = true,
                scrollBehavior = scrollBehavior
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackBarHostState) }
    ) { paddingValues ->
        // Main content with Column and proper scrolling structure
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Search Bar - moved outside LazyColumn
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.background
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    // Search Bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { 
                            searchQuery = it
                            // TODO: Implement search functionality
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                            .clip(RoundedCornerShape(28.dp)),
                        placeholder = { Text("Search by ID, user, or description") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        searchQuery = ""
                                        viewModel.loadAllDisputes()
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                    
                    // Filter Tabs - moved outside LazyColumn
                    ScrollableTabRow(
                        selectedTabIndex = when (selectedFilter) {
                            "all" -> 0
                            "open" -> 1
                            "in_progress" -> 2
                            "resolved" -> 3
                            else -> 0
                        },
                        edgePadding = 0.dp,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.primary,
                        divider = {
                            Divider(
                                thickness = 2.dp,
                                color = MaterialTheme.colorScheme.primaryContainer
                            )
                        }
                    ) {
                        Tab(
                            selected = selectedFilter == "all",
                            onClick = {
                                selectedFilter = "all"
                                viewModel.loadAllDisputes()
                            },
                            text = { Text("All") },
                            selectedContentColor = MaterialTheme.colorScheme.primary,
                            unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Tab(
                            selected = selectedFilter == "open",
                            onClick = {
                                selectedFilter = "open"
                                viewModel.filterDisputesByStatus("open")
                            },
                            text = { Text("Open") },
                            selectedContentColor = MaterialTheme.colorScheme.primary,
                            unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Tab(
                            selected = selectedFilter == "in_progress",
                            onClick = {
                                selectedFilter = "in_progress"
                                viewModel.filterDisputesByStatus("in_progress")
                            },
                            text = { Text("In Progress") },
                            selectedContentColor = MaterialTheme.colorScheme.primary,
                            unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Tab(
                            selected = selectedFilter == "resolved",
                            onClick = {
                                selectedFilter = "resolved"
                                viewModel.filterDisputesByStatus("resolved")
                            },
                            text = { Text("Resolved") },
                            selectedContentColor = MaterialTheme.colorScheme.primary,
                            unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            
            // Box with weight to constrain LazyColumn height
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                // LazyColumn with proper modifiers for scrolling
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Loading state
                    if (isLoading) {
                        item {
                            LoadingOverlay()
                        }
                    } 
                    // Empty state
                    else if (disputes.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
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
                                        text = "No disputes found",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } 
                    // Content state
                    else {
                        items(
                            items = disputes,
                            key = { dispute -> dispute.disputeId } // Stable keys for better performance
                        ) { dispute ->
                            // Use the AdvancedDisputeCard component for professional presentation
                            AdvancedDisputeCard(
                                disputeId = dispute.disputeId,
                                title = dispute.title,
                                description = dispute.description,
                                status = dispute.status,
                                priority = dispute.priority,
                                category = "Payment", // Default category since it's required
                                raisedBy = dispute.raisedBy,
                                raisedByRole = dispute.raisedByRole,
                                createdDate = dispute.createdAt,
                                lastUpdatedDate = dispute.updatedAt ?: dispute.createdAt,
                                assignedTo = dispute.assignedTo,
                                onClick = { /* Toggle expansion handled internally */ },
                                onViewDetails = {
                                    navController.navigate("dispute_details/${dispute.disputeId}")
                                },
                                onAssign = if (dispute.status.lowercase() == "open") {
                                    {
                                        selectedDispute = dispute
                                        // showAssignDialog = true
                                    }
                                } else null,
                                onResolve = if (dispute.status.lowercase() == "in_progress") {
                                    {
                                        selectedDispute = dispute
                                        showResolveDialog = true
                                    }
                                } else null,
                                onEscalate = if (dispute.status.lowercase() == "in_progress") {
                                    {
                                        selectedDispute = dispute
                                        // showEscalateDialog = true
                                    }
                                } else null,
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
        
        // Dispute Details Dialog - Moved outside of LazyColumn
        if (showDisputeDetails && selectedDispute != null) {
            Dialog(
                onDismissRequest = { showDisputeDetails = false }
            ) {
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Dispute Details",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(
                                onClick = { showDisputeDetails = false }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Close"
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        selectedDispute?.let { dispute ->
                            DisputeDetailItem(label = "ID", value = dispute.disputeId)
                            DisputeDetailItem(label = "Title", value = dispute.title)
                            DisputeDetailItem(label = "Description", value = dispute.description)
                            DisputeDetailItem(label = "Status", value = dispute.status.capitalizeWords())
                            DisputeDetailItem(label = "Priority", value = dispute.priority.capitalizeWords())
                            DisputeDetailItem(label = "Raised By", value = dispute.raisedBy)
                            DisputeDetailItem(label = "Role", value = dispute.raisedByRole)
                            DisputeDetailItem(label = "Created", value = formatDate(dispute.createdAt))
                            DisputeDetailItem(label = "Last Updated", value = formatDate(dispute.updatedAt))
                            dispute.assignedTo?.let {
                                DisputeDetailItem(label = "Assigned To", value = it)
                            }
                            dispute.resolution?.let {
                                DisputeDetailItem(label = "Resolution", value = it)
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = { showDisputeDetails = false }
                            ) {
                                Text("Close")
                            }
                        }
                    }
                }
            }
        }
        
        // Resolve Dispute Dialog
        if (showResolveDialog && selectedDispute != null) {
            AlertDialog(
                onDismissRequest = { showResolveDialog = false },
                title = { Text("Resolve Dispute") },
                text = {
                    Column {
                        Text("Enter resolution details for dispute #${selectedDispute?.disputeId}")
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = resolutionText,
                            onValueChange = { resolutionText = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Resolution") },
                            minLines = 3,
                            maxLines = 5
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            selectedDispute?.let { dispute ->
                                viewModel.resolveDispute(
                                    disputeId = dispute.disputeId,
                                    resolution = resolutionText,
                                    onSuccess = {
                                        showResolveDialog = false
                                        resolutionText = ""
                                    },
                                    onError = { errorMsg ->
                                        // Handle error - could show a snackbar or toast
                                        Log.e("DisputeCenterScreen", "Error resolving dispute: $errorMsg")
                                    }
                                )
                            }
                        },
                        enabled = resolutionText.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text("Resolve")
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = { showResolveDialog = false }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun DisputeStatusBadge(status: String) {
    val (backgroundColor, contentColor) = when (status.lowercase()) {
        "open" -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.error
        "in_progress" -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.primary
        "resolved" -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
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
            color = contentColor
        )
    }
}

@Composable
fun DisputeDetailItem(label: String, value: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Divider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

// Helper function to format timestamp to readable date
fun formatDate(timestamp: Long): String {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault())
    return dateFormat.format(Date(timestamp))
}

@Preview(showBackground = true)
@Composable
fun DisputeCenterScreenPreview() {
    INLSTheme {
        // DisputeCenterScreen(rememberNavController())
    }
}