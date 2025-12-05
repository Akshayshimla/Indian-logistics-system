package com.inls.ui.screens.superadmin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CurrencyRupee
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.inls.data.local.db.entity.UnionEntity
import com.inls.ui.components.dashboard.AdvancedTopAppBar
import com.inls.ui.components.dashboard.TopAppBarAction
import com.inls.ui.components.dashboard.TopAppBarStatus
import com.inls.ui.theme.INLSTheme
import com.inls.ui.viewmodels.SuperAdminViewModel
import com.inls.utils.StringUtils.capitalizeWords
import kotlinx.coroutines.launch

/**
 * Screen to display detailed information about a specific union
 * Features:
 * - Union profile information
 * - Union status management
 * - Union admin management
 * - Union statistics
 * - Union documents
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnionDetailsScreen(
    navController: NavController,
    unionId: String,
    viewModel: SuperAdminViewModel = hiltViewModel()
) {
    val scope = rememberCoroutineScope()
    val snackBarHostState = remember { SnackbarHostState() }
    
    // State
    var isLoading by remember { mutableStateOf(true) }
    var union by remember { mutableStateOf<UnionEntity?>(null) }
    
    // Load union details
    LaunchedEffect(unionId) {
        isLoading = true
//        viewModel.getUnionById(unionId)
        isLoading = false
    }
    
    // Observe union details
//    LaunchedEffect(Unit) {
//        viewModel.selectedUnion.collect { selectedUnion ->
//            union = selectedUnion
//        }
//    }
    
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            AdvancedTopAppBar(
                title = "Union Details",
                subtitle = union?.name ?: "Loading...",
                navigationIcon = Icons.Default.ArrowBack,
                onNavigationClick = { navController.popBackStack() },
                actions = listOf(
                    TopAppBarAction(
                        icon = Icons.Outlined.Edit,
                        label = "Edit",
                        onClick = { /* Edit union */ }
                    ),
                    TopAppBarAction(
                        icon = if (union?.status == "approved") Icons.Outlined.Block else Icons.Outlined.CheckCircle,
                        label = if (union?.status == "approved") "Suspend" else "Approve",
                        onClick = {
                            scope.launch {
                                if (union?.status == "approved") {
                                    viewModel.suspendUnion(unionId)
                                    snackBarHostState.showSnackbar("Union suspended")
                                } else {
                                    viewModel.approveUnion(unionId)
                                    snackBarHostState.showSnackbar("Union approved")
                                }
                            }
                        }
                    )
                ),
                statusIndicator = TopAppBarStatus(
                    text = union?.status?.capitalizeWords() ?: "Loading",
                    type = when (union?.status) {
                        "approved" -> "success"
                        "pending" -> "warning"
                        "suspended" -> "error"
                        else -> "neutral"
                    }
                ),
                useGradientBackground = true,
                useAnimatedBackground = true,
                scrollBehavior = scrollBehavior
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackBarHostState) }
    ) { paddingValues ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (union == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("Union not found")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Union Profile Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Union Profile",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Divider()
                        
                        UnionDetailItem(label = "Union ID", value = union?.unionId ?: "")
                        UnionDetailItem(label = "Name", value = union?.name ?: "")
                        UnionDetailItem(label = "Location", value = union?.state ?: "")
                        union?.createdAt?.let { UnionDetailItem(label = "Registration Date", value = formatDate(it)) }
                        UnionDetailItem(label = "Status", value = union?.status?.capitalizeWords() ?: "")
                        UnionDetailItem(label = "Contact Email", value = union?.email ?: "")
                        UnionDetailItem(label = "Contact Phone", value = union?.contactNumber ?: "")
                    }
                }
                
                // Union Statistics Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Union Statistics",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Divider()
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatisticItem(
                                label = "Members",
                                value = "0", // Replace with actual data
                                icon = Icons.Outlined.People
                            )
                            
                            StatisticItem(
                                label = "Trips",
                                value = "0", // Replace with actual data
                                icon = Icons.Outlined.LocalShipping
                            )
                            
                            StatisticItem(
                                label = "Revenue",
                                value = "₹0", // Replace with actual data
                                icon = Icons.Outlined.CurrencyRupee
                            )
                        }
                    }
                }
                
                // Union Admins Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Union Admins",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            
                            FilledTonalButton(
                                onClick = { /* Add admin */ }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PersonAdd,
                                    contentDescription = "Add Admin"
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add Admin")
                            }
                        }
                        
                        Divider()
                        
                        Text(
                            text = "No admins found",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { /* View documents */ },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Description,
                            contentDescription = "View Documents"
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("View Documents")
                    }
                    
                    Button(
                        onClick = { /* View transactions */ },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Receipt,
                            contentDescription = "View Transactions"
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Transactions")
                    }
                }
            }
        }
    }
}

@Composable
fun UnionDetailItem(label: String, value: String) {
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
            text = value.ifEmpty { "Not provided" },
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
fun StatisticItem(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true)
@Composable
fun UnionDetailsScreenPreview() {
    INLSTheme {
        UnionDetailsScreen(
            navController = rememberNavController(),
            unionId = "union_1"
        )
    }
}