package com.inls.ui.screens.superadmin

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.inls.ui.components.dashboard.AdvancedTopAppBar
import com.inls.ui.components.dashboard.ShimmerLoadingGrid
import com.inls.ui.components.dashboard.TopAppBarAction
import com.inls.ui.components.dashboard.TopAppBarStatus
import com.inls.ui.theme.INLSTheme
import com.inls.ui.viewmodels.SuperAdminViewModel
import kotlinx.coroutines.launch

/**
 * RbacManagementScreen for managing role-based access control in the INLS app.
 * Provides functionality to manage users, roles, and permissions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RbacManagementScreen(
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

    // Tab state
    val tabTitles = listOf("Users", "Roles", "Permissions")
    var selectedTabIndex by remember { mutableStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }

    // Scroll behavior for collapsing top app bar
    val scrollBehavior =
        TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            AdvancedTopAppBar(
                title = "RBAC Management",
                subtitle = "Manage users, roles and permissions",
                navigationIcon = Icons.Default.ArrowBack,
                onNavigationClick = { navController.popBackStack() },
                actions = listOf(
                    TopAppBarAction(
                        icon = Icons.Default.Search,
                        label = "Search",
                        onClick = { /* Toggle search bar */ }
                    ),
                    TopAppBarAction(
                        icon = Icons.Outlined.Refresh,
                        label = "Refresh",
                        onClick = { 
                            scope.launch {
                                viewModel.loadDashboardMetrics()
                                snackBarHostState.showSnackbar("RBAC data refreshed")
                            }
                        }
                    ),
                    TopAppBarAction(
                        icon = Icons.Outlined.Add,
                        label = "Add New",
                        onClick = { /* Will be handled by individual tabs */ },
                        isPrimary = true
                    )
                ),
                statusIndicator = TopAppBarStatus(
                    text = tabTitles[selectedTabIndex],
                    type = "info"
                ),
                useGradientBackground = true,
                useAnimatedBackground = true
            )
        },
        snackbarHost = { SnackbarHost(snackBarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Tab row
            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = { Text(title) }
                    )
                }
            }

            // Search bar
            SearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                onSearch = { /* No action needed, search is live */ },
                active = false,
                onActiveChange = { /* No action needed */ },
                placeholder = { Text("Search ${tabTitles[selectedTabIndex].lowercase()}...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) { /* No suggestions needed */ }

            // Content based on selected tab
            Box(modifier = Modifier.fillMaxSize()) {
                // Loading state
                androidx.compose.animation.AnimatedVisibility(
                    visible = isLoading,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    ShimmerLoadingGrid(
                        itemCount = 10,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Content state
                androidx.compose.animation.AnimatedVisibility(
                    visible = !isLoading,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    when (selectedTabIndex) {
                        0 -> UsersTabContent(viewModel = viewModel, searchQuery = searchQuery)
                        1 -> RolesTabContent(viewModel = viewModel, searchQuery = searchQuery)
                        2 -> PermissionsTabContent(
                            viewModel = viewModel,
                            searchQuery = searchQuery
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UsersTabContent(
    viewModel: SuperAdminViewModel,
    searchQuery: String = ""
) {
    // Delegate to the UsersTab composable from RbacManagementScreenUsers.kt
    UsersTab(viewModel = viewModel, searchQuery = searchQuery)
}

@Composable
private fun RolesTabContent(
    viewModel: SuperAdminViewModel,
    searchQuery: String = ""
) {
    // Delegate to the RolesTab composable from RbacManagementScreenRoles.kt
    RolesTab(viewModel = viewModel, searchQuery = searchQuery)
}

@Composable
private fun PermissionsTabContent(
    viewModel: SuperAdminViewModel,
    searchQuery: String = ""
) {
    // Delegate to the PermissionsTab composable from RbacManagementScreenPermissions.kt
    PermissionsTab(viewModel = viewModel, searchQuery = searchQuery)
}

@Preview(showBackground = true)
@Composable
fun RbacManagementScreenPreview() {
    INLSTheme {
        RbacManagementScreen(navController = rememberNavController())
    }
}
