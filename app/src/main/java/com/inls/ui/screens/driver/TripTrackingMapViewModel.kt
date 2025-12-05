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
 * UI State for the Trip Tracking Map Screen
 */
data class TripTrackingMapUiState(
    val isLoading: Boolean = true,
    val trip: TripUiModel? = null,
    val navigationActive: Boolean = false,
    val error: String? = null,
    val customerName: String? = null,
    val customerPhone: String? = null,
    val estimatedArrival: String? = null,
    val remainingDistance: String? = null,
    val remainingDuration: String? = null,
    val nextDirection: String? = null
)

/**
 * ViewModel for the Trip Tracking Map Screen
 */
@HiltViewModel
class TripTrackingMapViewModel @Inject constructor(
    private val tripRepository: TripRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(TripTrackingMapUiState())
    val uiState: StateFlow<TripTrackingMapUiState> = _uiState.asStateFlow()
    
    /**
     * Load trip data by ID
     */
    fun loadTrip(tripId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            try {
                val tripId = tripId
                val trip = tripRepository.getTripById(tripId)
                
                if (trip != null) {
                    val customer = userRepository.getUserById(trip.customerId)
                    
                    if (customer != null) {
                        // Format date for display
                        val dateFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
                        val estimatedArrival = dateFormat.format(Date(System.currentTimeMillis() + 45 * 60 * 1000)) // Mock: current time + 45 minutes
                        val formattedStartTime = dateFormat.format(Date(trip.startTime ?: System.currentTimeMillis()))
                        val formattedEndTime = trip.endTime?.let { dateFormat.format(Date(it)) }
                        
                        // Create UI model
                        val tripUiModel = TripUiModel(
                            tripId = trip.tripId,
                            status = trip.status,
                            originAddress = trip.startLocation,
                            destinationAddress = trip.endLocation,
                            startTime = trip.startTime ?: System.currentTimeMillis(),
                            endTime = trip.endTime,
                            formattedStartTime = formattedStartTime,
                            formattedEndTime = formattedEndTime,
                            customerName = customer.name,
                            customerPhone = customer.phoneNumber,
                            estimatedArrival = estimatedArrival,
                            remainingDistance = "12.5 km", // Mock data
                            remainingDuration = "45 min", // Mock data
                            nextDirection = "Turn right onto Main Street in 500m" // Mock data
                        )
                        
                        _uiState.update { 
                            it.copy(
                                isLoading = false,
                                trip = tripUiModel,
                                customerName = customer.name,
                                customerPhone = customer.phoneNumber,
                                estimatedArrival = estimatedArrival,
                                remainingDistance = "12.5 km", // Mock data
                                remainingDuration = "45 min", // Mock data
                                nextDirection = "Turn right onto Main Street in 500m", // Mock data
                                error = null
                            )
                        }
                    } else {
                        _uiState.update { 
                            it.copy(
                                isLoading = false,
                                error = "Customer not found"
                            )
                        }
                    }
                } else {
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            error = "Trip not found"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Unknown error"
                    )
                }
            }
        }
    }
    
    /**
     * Start navigation
     */
    fun startNavigation() {
        _uiState.update { it.copy(navigationActive = true) }
    }
    
    /**
     * Stop navigation
     */
    fun stopNavigation() {
        _uiState.update { it.copy(navigationActive = false) }
    }
    
    /**
     * Call customer
     */
    fun callCustomer() {
        // In a real app, this would initiate a phone call
        println("Calling customer: ${uiState.value.customerPhone}")
    }
    
    /**
     * Send SMS to customer
     */
    fun sendSmsToCustomer() {
        // In a real app, this would open the SMS app
        println("Sending SMS to customer: ${uiState.value.customerPhone}")
    }
    
    /**
     * Mark trip as complete
     */
    fun markTripComplete() {
        viewModelScope.launch {
            val trip = uiState.value.trip
            
            if (trip != null) {
                try {
                    tripRepository.updateTripStatus(trip.tripId, "completed")
                    tripRepository.updateTripEndTime(trip.tripId, System.currentTimeMillis())
                    
                    _uiState.update { 
                        it.copy(
                            trip = it.trip?.copy(
                                status = "completed",
                                endTime = System.currentTimeMillis()
                            )
                        )
                    }
                } catch (e: Exception) {
                    _uiState.update { 
                        it.copy(
                            error = e.message ?: "Unknown error"
                        )
                    }
                }
            }
        }
    }
    
    /**
     * Update driver location
     */
    fun updateDriverLocation(latitude: Double, longitude: Double) {
        // In a real implementation, this would update the driver's location
        // in a real-time database like Firebase
        println("Driver location updated: $latitude, $longitude")
    }
}

/**
 * UI Model for Trip data display
 */
data class TripUiModel(
    val tripId: String,
    val status: String,
    val originAddress: String,
    val destinationAddress: String,
    val startTime: Long,
    val endTime: Long?,
    val formattedStartTime: String,
    val formattedEndTime: String?,
    val customerName: String?,
    val customerPhone: String?,
    val estimatedArrival: String?,
    val remainingDistance: String?,
    val remainingDuration: String?,
    val nextDirection: String?
)
