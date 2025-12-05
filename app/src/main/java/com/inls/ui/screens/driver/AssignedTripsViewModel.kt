package com.inls.ui.screens.driver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inls.data.repository.TripRepository
import com.inls.data.repository.UserRepository
import com.inls.ui.screens.driver.models.TripUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

/**
 * UI State for the Assigned Trips Screen
 */
data class AssignedTripsUiState(
    val isLoading: Boolean = true,
    val trips: List<TripUiModel> = emptyList(),
    val error: String? = null
)

/**
 * ViewModel for the Assigned Trips Screen
 */
@HiltViewModel
class AssignedTripsViewModel @Inject constructor(
    private val tripRepository: TripRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(AssignedTripsUiState())
    val uiState: StateFlow<AssignedTripsUiState> = _uiState.asStateFlow()
    
    init {
        loadTrips()
    }
    
    private fun loadTrips() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                
                // Get current user
                val currentUser = userRepository.getCurrentUser()
                
                if (currentUser != null && currentUser.role == "DRIVER") {
                    // Load trips for the driver with status "assigned" or "in_progress"
                    val assignedTrips = tripRepository.getTripsByDriverAndStatus(currentUser.userId, "assigned")
                    val inProgressTrips = tripRepository.getTripsByDriverAndStatus(currentUser.userId, "in_progress")
                    val trips = (assignedTrips + inProgressTrips).distinctBy { trip -> trip.tripId }
                    
                    // Format dates
                    val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
                    
                    // Map to UI models
                    val tripUiModels = trips.map { trip ->
                        // Get customer details
                        val customer = userRepository.getUserById(trip.customerId)
                        
                        TripUiModel(
                            tripId = trip.tripId,
                            status = trip.status,
                            originAddress = trip.startLocation,
                            destinationAddress = trip.endLocation,
                            startTime = trip.startTime ?: 0,
                            endTime = trip.endTime,
                            formattedStartTime = trip.startTime?.let { startTime -> dateFormat.format(Date(startTime)) } ?: "N/A",
                            formattedEndTime = trip.endTime?.let { endTime -> dateFormat.format(Date(endTime)) },
                            customerName = customer?.name ?: "Unknown Customer",
                            customerPhone = customer?.phoneNumber ?: "N/A",
                            estimatedArrival = "Calculating...",
                            remainingDistance = null,
                            remainingDuration = null,
                            nextDirection = null
                        )
                    }
                    
                    // Sort trips by status priority and then by start time (newest first)
                    val sortedTrips = tripUiModels.sortedWith(
                        compareBy<TripUiModel> { trip -> 
                            when (trip.status.lowercase()) {
                                "in_progress" -> 0
                                "pending", "assigned" -> 1
                                "completed" -> 2
                                "cancelled" -> 3
                                else -> 4
                            }
                        }.thenByDescending { it.startTime }
                    )
                    
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            trips = sortedTrips,
                            error = null
                        )
                    }
                } else {
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            error = "No driver user found or current user is not a driver"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        error = "Error loading trips: ${e.message}"
                    )
                }
            }
        }
    }
    
    /**
     * Refresh the trips list
     */
    fun refreshTrips() {
        loadTrips()
    }
}
