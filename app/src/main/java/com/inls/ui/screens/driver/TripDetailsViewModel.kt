package com.inls.ui.screens.driver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inls.data.repository.ShipmentRepository
import com.inls.data.repository.TripRepository
import com.inls.data.repository.UserRepository
import com.inls.data.repository.VehicleRepository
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
 * UI State for the Trip Details Screen
 */
data class TripDetailsUiState(
    val isLoading: Boolean = true,
    val tripId: String = "",
    val status: String = "",
    val originAddress: String = "",
    val destinationAddress: String = "",
    val startTime: Long = 0L,
    val endTime: Long? = null,
    val formattedStartTime: String = "",
    val formattedEndTime: String? = null,
    val distance: String = "",
    val estimatedDuration: String = "",
    val shipmentId: String = "",
    val shipmentType: String = "",
    val weight: String = "",
    val specialInstructions: String? = null,
    val vehicleNumber: String = "",
    val vehicleType: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val error: String? = null
)

/**
 * ViewModel for the Trip Details Screen
 */
@HiltViewModel
class TripDetailsViewModel @Inject constructor(
    private val tripRepository: TripRepository,
    private val shipmentRepository: ShipmentRepository,
    private val vehicleRepository: VehicleRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(TripDetailsUiState())
    val uiState: StateFlow<TripDetailsUiState> = _uiState.asStateFlow()
    
    /**
     * Load trip details for the given trip ID
     */
    fun loadTripDetails(tripId: String) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                
                // Load trip details
                val trip = tripRepository.getTripById(tripId)
                
                if (trip != null) {
                    // Load related shipment
                    val shipment = shipmentRepository.getShipmentById(trip.shipmentId)
                    
                    // Load vehicle - in a real app, we would get the vehicle ID from the trip
                    // For now, we'll use the driver's assigned vehicle or a default one
                    val vehicle = vehicleRepository.getActiveVehicleForDriver(trip.driverId)
                    
                    // Load customer
                    val customer = userRepository.getUserById(shipment?.customerId ?: "")
                    
                    // Format dates
                    val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
                    val formattedStartTime = dateFormat.format(Date(trip.startTime ?: System.currentTimeMillis()))
                    val formattedEndTime = trip.endTime?.let { dateFormat.format(Date(it)) }
                    
                    // Calculate distance and duration (in a real app, this would come from the API)
                    val distance = "45.7 km" // Placeholder
                    val estimatedDuration = "1h 15m" // Placeholder
                    
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            tripId = trip.tripId,
                            status = trip.status,
                            originAddress = trip.startLocation,
                            destinationAddress = trip.endLocation,
                            startTime = trip.startTime ?: System.currentTimeMillis(),
                            endTime = trip.endTime,
                            formattedStartTime = formattedStartTime,
                            formattedEndTime = formattedEndTime,
                            distance = distance,
                            estimatedDuration = estimatedDuration,
                            shipmentId = shipment?.shipmentId ?: "",
                            shipmentType = shipment?.type ?: "",
                            weight = "${shipment?.weightKg ?: 0} kg",
                            specialInstructions = shipment?.specialInstructions,
                            vehicleNumber = vehicle?.registrationNumber ?: "",
                            vehicleType = vehicle?.type ?: "",
                            customerName = customer?.name ?: "",
                            customerPhone = customer?.phoneNumber ?: "",
                            error = null
                        )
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
                        error = "Error loading trip details: ${e.message}"
                    )
                }
            }
        }
    }
    
    /**
     * Start the trip (change status from ASSIGNED to IN_PROGRESS)
     */
    fun startTrip(tripId: String) {
        viewModelScope.launch {
            try {
                tripRepository.updateTripStatus(tripId, "IN_PROGRESS")
                loadTripDetails(tripId) // Reload trip details
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(error = "Failed to start trip: ${e.message}")
                }
            }
        }
    }
    
    /**
     * Mark the trip as complete (this will navigate to the confirmation screen)
     */
    fun markTripComplete(tripId: String) {
        // This function is not needed as we navigate to the MarkTripComplete screen
        // where the actual completion logic will be handled
    }
}
