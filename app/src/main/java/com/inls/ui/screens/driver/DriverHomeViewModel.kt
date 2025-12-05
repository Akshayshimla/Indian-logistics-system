package com.inls.ui.screens.driver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inls.data.repository.TripRepository
import com.inls.data.repository.UserRepository
import com.inls.data.repository.VehicleRepository
import com.inls.data.repository.KycRepository
import com.inls.data.model.Trip
import com.inls.data.model.Vehicle
import com.inls.data.model.KycRecord
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import timber.log.Timber

/**
 * UI State for the Driver Home Screen
 */
data class DriverHomeUiState(
    val isLoading: Boolean = true,
    val driverName: String = "",
    val profilePictureUrl: String? = null,
    val kycStatus: String = "pending", // pending, approved, rejected
    val hasAssignedTrip: Boolean = false,
    val currentTripId: String = "",
    val tripStartLocation: String = "",
    val tripEndLocation: String = "",
    val tripStartTime: String = "",
    val tripStatus: String = "",
    val earnings: String = "",
    val assignedTrips: Int = 0,
    val vehicleNumber: String = "",
    val unreadNotificationsCount: Int = 0,
    val error: String? = null
)

/**
 * ViewModel for the Driver Home Screen
 */
@HiltViewModel
class DriverHomeViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val tripRepository: TripRepository,
    private val vehicleRepository: VehicleRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(DriverHomeUiState())
    val uiState: StateFlow<DriverHomeUiState> = _uiState.asStateFlow()
    
    init {
        loadDriverData()
    }
    
    private fun loadDriverData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            try {
                // Get current user off the main thread
                val currentUser = userRepository.getCurrentUser()
                
                if (currentUser != null && currentUser.role.equals("driver", ignoreCase = true)) {
                    // Load data in parallel using coroutines
                    val kycRecord = async { userRepository.getKycRecordForUser(currentUser.userId) }
                    val assignedTrips = async { tripRepository.getTripsByDriverAndStatus(currentUser.userId, "assigned") }
                    val inProgressTrips = async { tripRepository.getTripsByDriverAndStatus(currentUser.userId, "in_progress") }
                    val vehicles = async { vehicleRepository.getVehiclesForDriver(currentUser.userId) }
                    
                    // Await all async operations
                    val results = awaitAll(
                        kycRecord, assignedTrips, inProgressTrips, vehicles
                    )
                    
                    // Process the results with proper casting
                    val kyc = results[0] as? KycRecord
                    val assigned = results[1] as? List<Trip> ?: emptyList()
                    val inProgress = results[2] as? List<Trip> ?: emptyList()
                    val vehicleList = results[3] as? List<Vehicle> ?: emptyList()
                    
                    // Process the results
                    val allTrips = (assigned + inProgress).distinctBy { it.tripId }
                    val currentTrip = allTrips.firstOrNull()
                    val vehicle = vehicleList.firstOrNull()
                    val unreadNotifications = 0 // TODO: Implement unread notifications count
                    
                    // Format date for display
                    val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
                    val formattedStartTime = currentTrip?.startTime?.let { 
                        dateFormat.format(Date(it)) 
                    } ?: ""
                    
                    // Update UI state
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            driverName = currentUser.name,
                            profilePictureUrl = null, // UserEntity doesn't have profilePictureUrl field
                            kycStatus = kyc?.status ?: "pending",
                            hasAssignedTrip = currentTrip != null,
                            currentTripId = currentTrip?.tripId ?: "",
                            tripStartLocation = currentTrip?.pickupLocation ?: "",
                            tripEndLocation = currentTrip?.dropLocation ?: "",
                            tripStartTime = formattedStartTime,
                            tripStatus = currentTrip?.status ?: "",
                            earnings = "₹${currentTrip?.fare?.toString() ?: "0.00"}",
                            assignedTrips = allTrips.size,
                            vehicleNumber = vehicle?.registrationNumber ?: "",
                            unreadNotificationsCount = unreadNotifications
                        )
                    }
                } else {
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            error = "No driver user found or current user is not a driver"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        error = "Error loading driver data: ${e.message}"
                    )
                }
            }
        }
    }
    
    /**
     * Refresh the driver data
     */
    fun refreshData() {
        _uiState.update { it.copy(isLoading = true) }
        loadDriverData()
    }
}
