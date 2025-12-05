package com.inls.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inls.data.local.db.entity.TripEntity
import com.inls.data.model.TripStatus
import com.inls.data.repository.TripRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.onStart

@OptIn(FlowPreview::class)
@HiltViewModel
class ActiveTripsViewModel @Inject constructor(
    private val tripRepository: TripRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ActiveTripsUiState())
    val uiState: StateFlow<ActiveTripsUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    private val _selectedStatus = MutableStateFlow<TripStatus?>(null)
    
    init {
        // Load trips and apply filters when search query or status changes
        viewModelScope.launch {
            combine(
                tripRepository.observeActiveTrips(),
                _searchQuery.debounce(300).distinctUntilChanged(),
                _selectedStatus
            ) { trips, query, status ->
                // Apply search and filter
                val filteredTrips = trips
                    .filter { trip ->
                        // Filter by status if selected
                        (status == null || trip.status == status.name.lowercase()) &&
                        // Filter by search query (case-insensitive)
                        (query.isBlank() || 
                         trip.tripId.contains(query, ignoreCase = true) ||
                         trip.startLocation.contains(query, ignoreCase = true) ||
                         trip.endLocation.contains(query, ignoreCase = true))
                    }
                    .sortedByDescending { it.startTime }
                
                // Update UI state with filtered trips and current filter values
                _uiState.value.copy(
                    trips = trips,
                    filteredTrips = filteredTrips,
                    searchQuery = query,
                    selectedStatus = status
                )
            }
            .onStart { _uiState.update { it.copy(isLoading = true, error = null) } }
            .collect { updatedState ->
                _uiState.update { 
                    updatedState.copy(
                        isLoading = false,
                        error = null
                    )
                }
            }
        }
    }

    /**
     * Filter trips by search query
     */
    fun filterTrips(query: String) {
        _searchQuery.value = query
    }
    
    /**
     * Filter trips by status
     */
    fun filterByStatus(status: TripStatus?) {
        _selectedStatus.value = status
    }
    
    /**
     * Update the search query
     */
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    /**
     * Update the selected status filter
     */
    fun setSelectedStatus(status: TripStatus?) {
        _selectedStatus.value = status
    }

    /**
     * Refresh the trips list
     */
    fun refresh() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true, error = null) }
                // Trigger a refresh by re-emitting the current values
                _searchQuery.emit(_searchQuery.value)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: "Failed to refresh trips") }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}

/**
 * UI state for the Active Trips screen
 */
data class ActiveTripsUiState(
    val trips: List<TripEntity> = emptyList(),
    val filteredTrips: List<TripEntity> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val selectedStatus: TripStatus? = null
)
