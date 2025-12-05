package com.inls.ui.screens.driver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inls.data.repository.ShipmentRepository
import com.inls.data.repository.TripRepository
import com.inls.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

/**
 * UI State for the Mark Trip Complete Screen
 */
data class MarkTripCompleteUiState(
    val isLoading: Boolean = true,
    val tripId: String = "",
    val originAddress: String = "",
    val destinationAddress: String = "",
    val customerName: String = "",
    val isSubmitting: Boolean = false,
    val error: String? = null
)

/**
 * ViewModel for the Mark Trip Complete Screen
 */
@HiltViewModel
class MarkTripCompleteViewModel @Inject constructor(
    private val tripRepository: TripRepository,
    private val shipmentRepository: ShipmentRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(MarkTripCompleteUiState())
    val uiState: StateFlow<MarkTripCompleteUiState> = _uiState.asStateFlow()
    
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
                    
                    // Load customer
                    val customer = userRepository.getUserById(shipment?.customerId ?: "")
                    
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            tripId = trip.tripId,
                            originAddress = trip.startLocation,
                            destinationAddress = trip.endLocation,
                            customerName = customer?.name ?: "",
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
     * Mark the trip as complete
     */
    fun markTripComplete(tripId: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isSubmitting = true) }
                
                // Update trip status to COMPLETED
                tripRepository.updateTripStatus(tripId, "COMPLETED")
                
                // Set the end time to now
                tripRepository.updateTripEndTime(tripId, System.currentTimeMillis())
                
                // In a real app, we would also:
                // 1. Generate payment record
                // 2. Update shipment status
                // 3. Send notifications
                // 4. Sync with backend
                
                _uiState.update { it.copy(isSubmitting = false) }
                onComplete(true)
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isSubmitting = false,
                        error = "Failed to complete trip: ${e.message}"
                    )
                }
                onComplete(false)
            }
        }
    }
}
