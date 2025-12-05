@file:OptIn(ExperimentalComposeUiApi::class)

package com.inls.ui.screens.trips

import android.annotation.SuppressLint
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.accompanist.placeholder.PlaceholderHighlight
import com.google.accompanist.placeholder.material.placeholder
import com.google.accompanist.placeholder.material.shimmer
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import com.inls.R
import com.inls.data.model.TripStatus
import com.inls.ui.components.trips.TripListItem
import com.inls.ui.viewmodels.ActiveTripsViewModel
import kotlinx.coroutines.launch

@SuppressLint("StateFlowValueCalledInComposition")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveTripsScreen(
    onBackClick: () -> Unit,
    onTripClick: (String) -> Unit = {},
    viewModel: ActiveTripsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val searchQuery = uiState.searchQuery
    val selectedStatus = uiState.selectedStatus

    // Swipe refresh state
    val isRefreshing = uiState.isLoading && uiState.trips.isNotEmpty()
    val swipeRefreshState = rememberSwipeRefreshState(isRefreshing)

    // Local state
    var searchQueryLocal by remember { mutableStateOf("") }
    var selectedStatusLocal by remember { mutableStateOf<TripStatus?>(null) }
    var isSearchActive by remember { mutableStateOf(false) }
    var showFilters by remember { mutableStateOf(false) }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }

    // Sync ViewModel state with local state
    LaunchedEffect(uiState.searchQuery) {
        if (searchQueryLocal != uiState.searchQuery) {
            searchQueryLocal = uiState.searchQuery
        }
    }

    LaunchedEffect(uiState.selectedStatus) {
        if (selectedStatusLocal != uiState.selectedStatus) {
            selectedStatusLocal = uiState.selectedStatus
        }
    }

    // Update ViewModel when local state changes
    LaunchedEffect(searchQueryLocal) {
        if (searchQueryLocal != uiState.searchQuery) {
            viewModel.setSearchQuery(searchQueryLocal)
        }
    }

    LaunchedEffect(selectedStatusLocal) {
        if (selectedStatusLocal != uiState.selectedStatus) {
            viewModel.setSelectedStatus(selectedStatusLocal)
        }
    }

    // Calculate active filter count based on ViewModel state
    val activeFilterCount = remember(uiState.searchQuery, uiState.selectedStatus) {
        var count = 0
        if (uiState.selectedStatus != null) count++
        if (uiState.searchQuery.isNotEmpty()) count++
        count
    }

    val scope = rememberCoroutineScope()
    val snackBarHostState = remember { SnackbarHostState() }

    // Show error message if there is one
    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            scope.launch {
                snackBarHostState.showSnackbar(
                    message = error,
                    withDismissAction = true
                )
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.active_trips),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                actions = {
                    // Search button
                    IconButton(
                        onClick = {
                            isSearchActive = !isSearchActive
                            if (!isSearchActive) {
                                // Clear search when deactivating
                                searchQueryLocal = ""
                                viewModel.filterTrips("")
                            } else {
                                // Focus the search field when activating
                                focusRequester.requestFocus()
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = if (isSearchActive) "Close search" else "Search",
                            tint = if (isSearchActive) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Filter button with badge
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(
                            onClick = { showFilters = !showFilters },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FilterList,
                                contentDescription = stringResource(id = R.string.filter),
                                tint = if (activeFilterCount > 0) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // Badge showing active filter count
                        if (activeFilterCount > 0) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .background(
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = CircleShape
                                    )
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .testTag("filter_badge"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(
                                        id = R.string.active_filters_count,
                                        activeFilterCount,
                                        stringResource(
                                            id = if (activeFilterCount == 1) R.string.filter_singular else R.string.filter_plural
                                        )
                                    ),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }

                    // Refresh button
                    IconButton(
                        onClick = { viewModel.refresh() },
                        enabled = !uiState.isLoading
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.refresh),
                            tint = if (uiState.isLoading) MaterialTheme.colorScheme.onSurface.copy(
                                alpha = 0.38f
                            )
                            else MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        snackbarHost = { SnackbarHost(remember { SnackbarHostState() }) },
        containerColor = MaterialTheme.colorScheme.surface
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Search bar (shown only when search is active)
            if (isSearchActive) {
                SearchBar(
                    query = searchQueryLocal,
                    onQueryChange = { newQuery ->
                        searchQueryLocal = newQuery
                        viewModel.filterTrips(newQuery)
                    },
                    onSearch = {
                        keyboardController?.hide()
                        viewModel.filterTrips(searchQueryLocal)
                    },
                    onClose = {
                        searchQueryLocal = ""
                        viewModel.filterTrips("")
                        isSearchActive = false
                    },
                    focusRequester = focusRequester,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            // Filter chips and active filters bar
            if (showFilters || activeFilterCount > 0) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f))
                ) {
                    // Active filters summary
                    if (activeFilterCount > 0) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .testTag("active_filters_summary"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(
                                    id = R.string.active_filters_count,
                                    activeFilterCount,
                                    stringResource(
                                        id = if (activeFilterCount == 1) R.string.filter_singular else R.string.filter_plural
                                    )
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            TextButton(
                                onClick = {
                                    searchQueryLocal = ""
                                    selectedStatusLocal = null
                                    viewModel.filterTrips("")
                                    viewModel.filterByStatus(null)
                                },
                                modifier = Modifier.padding(0.dp)
                            ) {
                                Text(
                                    text = stringResource(id = R.string.clear_all),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    // Status filter chips
                    if (showFilters) {
                        FilterChips(
                            selectedStatus = selectedStatusLocal,
                            onStatusSelected = { status ->
                                selectedStatusLocal = if (selectedStatusLocal == status) null else status
                                viewModel.filterByStatus(selectedStatusLocal)
                            },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Main content with pull-to-refresh
            SwipeRefresh(
                state = swipeRefreshState,
                onRefresh = { viewModel.refresh() },
                modifier = Modifier.fillMaxSize()
            ) {
                when {
                    uiState.isLoading && uiState.filteredTrips.isEmpty() -> {
                        // Show loading skeleton when first loading
                        LoadingSkeleton(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("loading_skeleton")
                        )
                    }

                    uiState.filteredTrips.isEmpty() -> {
                        // Show empty state
                        EmptyState(
                            title = if (searchQueryLocal.isNotEmpty() || selectedStatusLocal != null) {
                                stringResource(R.string.no_matching_trips)
                            } else {
                                stringResource(R.string.no_active_trips)
                            },
                            message = if (searchQuery.isNotEmpty() || selectedStatus != null) {
                                stringResource(R.string.no_matching_trips_description)
                            } else {
                                stringResource(R.string.no_active_trips_description)
                            }
                        )
                    }

                    else -> {
                        // Show trips list
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            items(uiState.filteredTrips.ifEmpty { uiState.trips }) { trip ->
                                TripListItem(
                                    trip = trip,
                                    onTripClick = onTripClick
                                )
                            }

                            // Add bottom padding
                            item {
                                Spacer(modifier = Modifier.height(24.dp))
                            }
                        }
                    }
                }
            }

            // Show loading indicator at the bottom when loading more items
            if (uiState.isLoading && uiState.trips.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                }
            }
        }
    }
}

/**
 * Search bar composable for filtering trips
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClose: () -> Unit,
    focusRequester: FocusRequester,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester)
                    .testTag("search_field"),
                placeholder = {
                    Text(
                        text = stringResource(id = R.string.search_trips),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    containerColor = Color.Transparent,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedLabelColor = Color.Transparent,
                    cursorColor = MaterialTheme.colorScheme.primary
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.clear_search)
                            )
                        }
                    }
                }
            )

            if (query.isNotEmpty()) {
                TextButton(onClick = onClose) {
                    Text(stringResource(R.string.cancel))
                }
            }
        }
    }
}

/**
 * Filter chips for trip status filtering
 */
@Composable
private fun FilterChips(
    selectedStatus: TripStatus?,
    onStatusSelected: (TripStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    val tripStatuses = TripStatus.entries.toTypedArray()

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = stringResource(R.string.filter_by_status),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
        ) {
            // Add an "All" chip
            AssistChip(
                onClick = { onStatusSelected(TripStatus.IN_PROGRESS) }, // Just a placeholder, we'll handle null in the callback
                label = { Text(stringResource(R.string.all)) },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = if (selectedStatus == null) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                ),
                border = if (selectedStatus == null) {
                    AssistChipDefaults.assistChipBorder(
                        borderColor = MaterialTheme.colorScheme.primary,
                        borderWidth = 1.dp
                    )
                } else {
                    null
                },
                modifier = Modifier.height(32.dp)
            )

            // Add a chip for each trip status
            tripStatuses.forEach { status ->
                AssistChip(
                    onClick = { onStatusSelected(status) },
                    label = {
                        Text(
                            text = status.value.replace("_", " ").replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = if (selectedStatus == status) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    ),
                    border = if (selectedStatus == status) {
                        AssistChipDefaults.assistChipBorder(
                            borderColor = MaterialTheme.colorScheme.primary,
                            borderWidth = 1.dp
                        )
                    } else {
                        null
                    },
                    modifier = Modifier.height(32.dp)
                )
            }
        }
    }
}

@Composable
private fun TripSkeletonItem() {
    // Animate the shimmer effect
    val transition = rememberInfiniteTransition()
    val translateAnim = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    val shimmerColors = listOf(
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
    )

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(0f, 0f),
        end = Offset(translateAnim.value * 1000, 0f)
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .placeholder(
                visible = true,
                highlight = PlaceholderHighlight.shimmer(),
                color = MaterialTheme.colorScheme.surfaceVariant
            )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Title skeleton
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(24.dp)
                    .background(brush = brush, shape = RoundedCornerShape(4.dp))
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Location skeletons
            repeat(2) {
                Row(
                    modifier = Modifier.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(brush = brush)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .height(16.dp)
                            .background(brush = brush, shape = RoundedCornerShape(4.dp))
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Status skeleton
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.3f)
                    .height(16.dp)
                    .background(brush = brush, shape = RoundedCornerShape(4.dp))
            )
        }
    }
}

@Composable
private fun LoadingSkeleton(
    modifier: Modifier = Modifier,
    count: Int = 3
) {
    Column(modifier = modifier) {
        repeat(count) {
            TripSkeletonItem()
        }
    }
}

@Composable
private fun EmptyState(
    title: String,
    message: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )
    }
}