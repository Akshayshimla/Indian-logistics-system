package com.inls.ui.screens.driver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inls.data.repository.KycRepository
import com.inls.data.repository.PaymentRepository
import com.inls.data.repository.TripRepository
import com.inls.data.repository.UserRepository
import com.inls.data.repository.VehicleRepository
import com.inls.data.model.KycRecord
import com.inls.data.model.PaymentRecord
import com.inls.data.model.Trip
import com.inls.data.model.Vehicle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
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
 * UI State for the Driver Profile Screen
 */
data class DriverProfileUiState(
    val isLoading: Boolean = true,
    val driverId: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phoneNumber: String = "",
    val email: String = "",
    val address: String = "",
    val joinDate: String = "",
    val profilePictureUrl: String? = null,
    val kycStatus: String = "PENDING",
    val hasVehicle: Boolean = false,
    val vehicleNumber: String = "",
    val vehicleType: String = "",
    val vehicleModel: String = "",
    val vehicleCapacity: String = "",
    val tripsCompleted: Int = 0,
    val totalEarnings: String = "₹0.00",
    val averageRating: Float = 0.0f,
    val error: String? = null
)

/**
 * ViewModel for the Driver Profile Screen
 */
@HiltViewModel
class DriverProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val kycRepository: KycRepository,
    private val vehicleRepository: VehicleRepository,
    private val tripRepository: TripRepository,
    private val paymentRepository: PaymentRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(DriverProfileUiState())
    val uiState: StateFlow<DriverProfileUiState> = _uiState.asStateFlow()
    
    init {
        loadDriverProfile()
    }
    
    private fun loadDriverProfile() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                
                // Get current user
                val currentUser = userRepository.getCurrentUser()
                
                if (currentUser != null && currentUser.role.equals("driver", ignoreCase = true)) {
                    // Launch database operations in parallel
                    val kycRecordDeferred = async { kycRepository.getKycRecordForUser(currentUser.userId) }
                    val vehiclesDeferred = async { vehicleRepository.getVehiclesForDriver(currentUser.userId) }
                    val completedTripsDeferred = async { tripRepository.getCompletedTripsForDriver(currentUser.userId) ?: emptyList() }
                    val paymentRecordsDeferred = async { paymentRepository.getPaymentRecordsForDriver(currentUser.userId) ?: emptyList() }
                    
                    // Await all database operations
                    val results = awaitAll(
                        kycRecordDeferred, 
                        vehiclesDeferred, 
                        completedTripsDeferred, 
                        paymentRecordsDeferred
                    )
                    
                    // Process the results with proper casting
                    val kycRecord = results[0] as? KycRecord
                    val vehicles = results[1] as? List<Vehicle> ?: emptyList()
                    val completedTrips = results[2] as? List<Trip> ?: emptyList()
                    val paymentRecords = results[3] as? List<PaymentRecord> ?: emptyList()
                    
                    val vehicle = vehicles.firstOrNull() ?: Vehicle()
                    val totalEarnings = paymentRecords.sumOf { it.amount }
                    val formattedTotalEarnings = "₹${String.format("%.2f", totalEarnings)}"
                    
                    // Calculate average rating
                    val averageRating = completedTrips
                        .filter { trip -> trip.rating != null }
                        .map { trip -> trip.rating ?: 0.0f }
                        .takeIf { ratings -> ratings.isNotEmpty() }
                        ?.average()
                        ?.toFloat() ?: 0.0f
                    
                    // Format join date
                    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    val formattedJoinDate = dateFormat.format(Date(currentUser.createdAt))
                    
                    // Split name into first and last name for UI display
                    val nameParts = currentUser.name.split(" ", limit = 2)
                    val firstName = nameParts.firstOrNull() ?: ""
                    val lastName = nameParts.getOrElse(1) { "" }
                    
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            driverId = currentUser.userId,
                            firstName = firstName,
                            lastName = lastName,
                            phoneNumber = currentUser.phoneNumber,
                            email = currentUser.email ?: "",
                            address = "Not provided", // Address field doesn't exist in User model
                            joinDate = formattedJoinDate,
                            profilePictureUrl = null, // UserEntity doesn't have profilePictureUrl field
                            kycStatus = kycRecord?.status ?: "PENDING",
                            hasVehicle = true,
                            vehicleNumber = vehicle.registrationNumber,
                            vehicleType = vehicle.type,
                            vehicleModel = vehicle.model,
                            vehicleCapacity = "${vehicle.capacity} tons",
                            tripsCompleted = completedTrips.size,
                            totalEarnings = formattedTotalEarnings,
                            averageRating = averageRating,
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
                        error = "Error loading profile: ${e.message}"
                    )
                }
            }
        }
    }
    
    /**
     * Refresh the driver profile data
     */
    fun refreshProfile() {
        loadDriverProfile()
    }
}
