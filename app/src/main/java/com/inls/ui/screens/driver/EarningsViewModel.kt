package com.inls.ui.screens.driver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inls.data.local.db.entity.PaymentRecordEntity
import com.inls.data.repository.PaymentRepository
import com.inls.data.repository.TripRepository
import com.inls.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

/**
 * Data class representing an earning history item in the UI
 */
data class EarningHistoryUiModel(
    val tripId: String,
    val date: String,
    val amount: String,
    val status: String
)

/**
 * UI State for the Earnings Screen
 */
data class EarningsUiState(
    val isLoading: Boolean = true,
    val totalEarnings: String = "₹0.00",
    val completedTrips: Int = 0,
    val pendingPayments: String = "₹0.00",
    val filterPeriod: String = "This Month",
    val earningsHistory: List<EarningHistoryUiModel> = emptyList(),
    val error: String? = null
)

/**
 * ViewModel for the Earnings Screen
 */
@HiltViewModel
class EarningsViewModel @Inject constructor(
    private val paymentRepository: PaymentRepository,
    private val tripRepository: TripRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(EarningsUiState())
    val uiState: StateFlow<EarningsUiState> = _uiState.asStateFlow()
    
    init {
        loadEarnings()
    }
    
    /**
     * Load earnings data for the current driver
     */
    fun loadEarnings() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                
                // Get current user
                val currentUser = userRepository.getCurrentUser()
                
                if (currentUser != null && currentUser.role == "DRIVER") {
                    // Get all completed trips for the driver
                    val completedTrips = tripRepository.getCompletedTripsForDriver(currentUser.userId)
                    
                    // Get all payment records for the driver
                    val paymentRecords = paymentRepository.getPaymentRecordsForDriver(currentUser.userId)
                    
                    // Filter payment records based on the selected period
                    val filteredPaymentRecords = filterPaymentsByPeriod(
                        paymentRecords,
                        _uiState.value.filterPeriod
                    )
                    
                    // Calculate total earnings
                    val totalEarnings = paymentRecords.sumOf { it.amount }
                    
                    // Calculate pending payments
                    val pendingPayments = paymentRecords
                        .filter { it.status == "PENDING" || it.status == "PROCESSING" }
                        .sumOf { it.amount }
                    
                    // Format currency
                    val formattedTotalEarnings = "₹${String.format("%.2f", totalEarnings)}"
                    val formattedPendingPayments = "₹${String.format("%.2f", pendingPayments)}"
                    
                    // Format date for display
                    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    
                    // Map to UI models
                    val earningsHistory = filteredPaymentRecords.map { payment ->
                        EarningHistoryUiModel(
                            tripId = payment.tripId ?: "",
                            date = dateFormat.format(Date(payment.timestamp)),
                            amount = "₹${String.format("%.2f", payment.amount)}",
                            status = payment.status
                        )
                    }
                    
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            totalEarnings = formattedTotalEarnings,
                            completedTrips = completedTrips.size,
                            pendingPayments = formattedPendingPayments,
                            earningsHistory = earningsHistory,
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
                        error = "Error loading earnings: ${e.message}"
                    )
                }
            }
        }
    }
    
    /**
     * Filter payment records based on the selected period
     */
    private fun filterPaymentsByPeriod(
        paymentRecords: List<PaymentRecordEntity>,
        period: String
    ): List<PaymentRecordEntity> {
        val calendar = Calendar.getInstance()
        val currentTime = calendar.timeInMillis
        
        return when (period) {
            "Today" -> {
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                val startOfDay = calendar.timeInMillis
                paymentRecords.filter { it.timestamp >= startOfDay }
            }
            "This Week" -> {
                calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                val startOfWeek = calendar.timeInMillis
                paymentRecords.filter { it.timestamp >= startOfWeek }
            }
            "This Month" -> {
                calendar.set(Calendar.DAY_OF_MONTH, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                val startOfMonth = calendar.timeInMillis
                paymentRecords.filter { it.timestamp >= startOfMonth }
            }
            "Last 3 Months" -> {
                calendar.add(Calendar.MONTH, -3)
                val threeMonthsAgo = calendar.timeInMillis
                paymentRecords.filter { it.timestamp >= threeMonthsAgo }
            }
            else -> paymentRecords // "All Time"
        }
    }
    
    /**
     * Update the filter period and reload earnings data
     */
    fun updateFilterPeriod(period: String) {
        _uiState.update { it.copy(filterPeriod = period) }
        loadEarnings()
    }
}
