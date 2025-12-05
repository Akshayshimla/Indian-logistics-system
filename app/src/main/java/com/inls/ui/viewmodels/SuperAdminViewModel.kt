package com.inls.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inls.data.local.db.entity.DisputeEntity
import com.inls.data.local.db.entity.UnionEntity
import com.inls.data.local.db.seeder.DatabaseSeeder
import com.inls.data.repository.DisputeRepository
import com.inls.data.repository.PaymentRepository
import com.inls.data.repository.TripRepository
import com.inls.data.repository.UnionRepository
import com.inls.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * ViewModel for SuperAdmin functionality.
 * Handles dashboard metrics, union management, and platform analytics.
 */
@HiltViewModel
class SuperAdminViewModel @Inject constructor(
    private val unionRepository: UnionRepository,
    private val tripRepository: TripRepository,
    private val disputeRepository: DisputeRepository,
    private val paymentRepository: PaymentRepository,
    private val userRepository: UserRepository,
    private val databaseSeeder: DatabaseSeeder
) : ViewModel() {

    // Dashboard metrics
    private val _totalUnions = MutableStateFlow(0)
    val totalUnions: StateFlow<Int> = _totalUnions.asStateFlow()

    private val _activeTrips = MutableStateFlow(0)
    val activeTrips: StateFlow<Int> = _activeTrips.asStateFlow()

    private val _totalRevenue = MutableStateFlow(0.0)
    val totalRevenue: StateFlow<Double> = _totalRevenue.asStateFlow()

    private val _openDisputes = MutableStateFlow(0)
    val openDisputes: StateFlow<Int> = _openDisputes.asStateFlow()

    // Pending union approvals count
    private val _pendingUnionApprovals = MutableStateFlow(0)
    val pendingUnionApprovals: StateFlow<Int> = _pendingUnionApprovals.asStateFlow()

    // Union management
    private val _unions = MutableStateFlow<List<UnionEntity>>(emptyList())
    val unions: StateFlow<List<UnionEntity>> = _unions.asStateFlow()

    private val _filteredUnions = MutableStateFlow<List<UnionEntity>>(emptyList())
    val filteredUnions: StateFlow<List<UnionEntity>> = _filteredUnions.asStateFlow()

    // Dispute management
    private val _disputes = MutableStateFlow<List<DisputeEntity>>(emptyList())
    val disputes: StateFlow<List<DisputeEntity>> = _disputes.asStateFlow()

    /**
     * Filter disputes by status
     * @param status The status to filter by (e.g., "open", "in_progress", "resolved")
     */
    fun filterDisputesByStatus(status: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val filteredDisputes = if (status == "all") {
                    disputeRepository.getAllDisputes()
                } else {
                    disputeRepository.getDisputesByStatus(status)
                }
                _disputes.value = filteredDisputes
                _isLoading.value = false
            } catch (e: Exception) {
                Timber.e(e, "Error filtering disputes by status: $status")
                _error.value = "Failed to filter disputes: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    // Loading states
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    /**
     * Initialize mock data for testing
     */
    fun initializeMockData() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                unionRepository.initializeMockData()
                tripRepository.initializeMockData()
                disputeRepository.initializeMockData()
                paymentRepository.initializeMockData()
                loadDashboardMetrics()
                _isLoading.value = false
            } catch (e: Exception) {
                Timber.e(e, "Error initializing mock data")
                _error.value = "Failed to initialize mock data: ${e.message}"
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Seed SuperAdmin data for testing
     * This will populate the database with comprehensive test data
     * for unions, trips, payments, disputes, and users
     */
    fun seedSuperAdminData() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                Timber.d("Starting SuperAdmin data seeding...")
                
                // Use the DatabaseSeeder to seed all SuperAdmin data
                databaseSeeder.seedSuperAdminData {
                    // Callback when seeding is complete
                    viewModelScope.launch {
                        // Refresh all data after seeding
                        loadDashboardMetrics()
                        loadAllUnions()
                        loadAllDisputes()
                        
                        _isLoading.value = false
                        Timber.d("SuperAdmin data seeding completed successfully")
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "Error seeding SuperAdmin data: ${e.message}")
                _error.value = "Failed to seed SuperAdmin data: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    /**
     * Load dashboard metrics
     */
    fun loadDashboardMetrics() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                
                // Load total unions count
                val unionCount = unionRepository.getUnionCount()
                _totalUnions.value = unionCount
                
                // Load active trips count
                val activeTripsCount = tripRepository.getActiveTripsCount()
                _activeTrips.value = activeTripsCount
                
                // Load total revenue for current month
                val revenue = paymentRepository.getCurrentMonthRevenue()
                _totalRevenue.value = revenue
                
                // Load open disputes count
                val openDisputesCount = disputeRepository.getOpenDisputesCount()
                _openDisputes.value = openDisputesCount
                
                // Load pending union approvals count
                val pendingApprovals = unionRepository.getPendingUnionsCount()
                _pendingUnionApprovals.value = pendingApprovals
                
                _isLoading.value = false
            } catch (e: Exception) {
                Timber.e(e, "Error loading dashboard metrics")
                _error.value = "Failed to load dashboard metrics: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    /**
     * Load all unions
     */
    fun loadAllUnions() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val allUnions = unionRepository.getAllUnions()
                _unions.value = allUnions
                _filteredUnions.value = allUnions
                _isLoading.value = false
            } catch (e: Exception) {
                Timber.e(e, "Error loading unions")
                _error.value = "Failed to load unions: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    /**
     * Filter unions by status
     */
    fun filterUnionsByStatus(status: String?) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                
                val filteredList = if (status == null || status == "all") {
                    unionRepository.getAllUnions()
                } else {
                    unionRepository.getUnionsByStatus(status)
                }
                
                _filteredUnions.value = filteredList
                _isLoading.value = false
            } catch (e: Exception) {
                Timber.e(e, "Error filtering unions by status: $status")
                _error.value = "Failed to filter unions: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    /**
     * Search unions by name or registration ID
     */
    fun searchUnions(query: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                
                val searchResults = if (query.isBlank()) {
                    unionRepository.getAllUnions()
                } else {
                    unionRepository.searchUnions(query)
                }
                
                _filteredUnions.value = searchResults
                _isLoading.value = false
            } catch (e: Exception) {
                Timber.e(e, "Error searching unions with query: $query")
                _error.value = "Failed to search unions: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    /**
     * Create a new union
     */
    fun createUnion(
        name: String,
        adminName: String,
        contactNumber: String,
        email: String,
        registrationId: String,
        region: String,
        address: String,
        description: String? = null,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                
                unionRepository.createUnion(
                    name = name,
                    adminName = adminName,
                    contactNumber = contactNumber,
                    email = email,
                    registrationId = registrationId,
                    region = region,
                    address = address,
                    city = address.split(",").firstOrNull()?.trim() ?: region, // Extract city from address or use region
                    state = region, // Use region as state
                    description = description
                )
                
                // Refresh unions list
                loadAllUnions()
                
                // Refresh dashboard metrics
                loadDashboardMetrics()
                
                _isLoading.value = false
                onSuccess()
            } catch (e: Exception) {
                Timber.e(e, "Error creating union")
                _error.value = "Failed to create union: ${e.message}"
                _isLoading.value = false
                onError(e.message ?: "Unknown error occurred")
            }
        }
    }

    /**
     * Update union status (approve, suspend, etc.)
     */
    fun updateUnionStatus(
        unionId: String,
        status: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                
                val success = unionRepository.updateUnionStatus(unionId, status)
                
                if (success) {
                    // Refresh unions list
                    loadAllUnions()
                    
                    // Refresh dashboard metrics
                    loadDashboardMetrics()
                    
                    _isLoading.value = false
                    onSuccess()
                } else {
                    throw Exception("Failed to update union status")
                }
            } catch (e: Exception) {
                Timber.e(e, "Error updating union status: $unionId to $status")
                _error.value = "Failed to update union status: ${e.message}"
                _isLoading.value = false
                onError(e.message ?: "Unknown error occurred")
            }
        }
    }

    /**
     * Delete a union
     */
    fun deleteUnion(
        unionId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                
                val success = unionRepository.deleteUnion(unionId)
                
                if (success) {
                    // Refresh unions list
                    loadAllUnions()
                    
                    // Refresh dashboard metrics
                    loadDashboardMetrics()
                    
                    _isLoading.value = false
                    onSuccess()
                } else {
                    throw Exception("Failed to delete union")
                }
            } catch (e: Exception) {
                Timber.e(e, "Error deleting union: $unionId")
                _error.value = "Failed to delete union: ${e.message}"
                _isLoading.value = false
                onError(e.message ?: "Unknown error occurred")
            }
        }
    }

    /**
     * Load all disputes
     */
    fun loadAllDisputes() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val allDisputes = disputeRepository.getAllDisputes()
                _disputes.value = allDisputes
                _isLoading.value = false
            } catch (e: Exception) {
                Timber.e(e, "Error loading disputes")
                _error.value = "Failed to load disputes: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    /**
     * Resolve a dispute with the given resolution note
     * @param disputeId The ID of the dispute to resolve
     * @param resolution The resolution details
     * @param onSuccess Callback when the dispute is resolved successfully
     * @param onError Callback when there's an error resolving the dispute
     */
    fun resolveDispute(
        disputeId: String,
        resolution: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                
                // Update the dispute status to resolved and set the resolution
                disputeRepository.resolveDispute(disputeId, resolution)
                
                // Refresh the disputes list
                loadAllDisputes()
                
                // Refresh dashboard metrics
                loadDashboardMetrics()
                
                _isLoading.value = false
                onSuccess()
            } catch (e: Exception) {
                Timber.e(e, "Error resolving dispute: $disputeId")
                _error.value = "Failed to resolve dispute: ${e.message}"
                _isLoading.value = false
                onError(e.message ?: "Unknown error occurred")
            }
        }
    }

    /**
     * Approve a pending union
     */
    fun approveUnion(unionId: String) {
        updateUnionStatus(
            unionId = unionId,
            status = "approved",
            onSuccess = {
                viewModelScope.launch {
                    _error.value = "Union approved successfully"
                    loadAllUnions()
                    loadDashboardMetrics()
                }
            },
            onError = { errorMsg ->
                _error.value = errorMsg
            }
        )
    }

    /**
     * Activate a suspended union
     */
    fun activateUnion(unionId: String) {
        updateUnionStatus(
            unionId = unionId,
            status = "approved", // Change status from suspended to approved
            onSuccess = {
                viewModelScope.launch {
                    _error.value = "Union activated successfully"
                    loadAllUnions()
                    loadDashboardMetrics()
                }
            },
            onError = { errorMsg ->
                _error.value = errorMsg
            }
        )
    }

    /**
     * Suspend an approved union
     */
    fun suspendUnion(unionId: String) {
        updateUnionStatus(
            unionId = unionId,
            status = "suspended",
            onSuccess = {
                viewModelScope.launch {
                    _error.value = "Union suspended successfully"
                    loadAllUnions()
                    loadDashboardMetrics()
                }
            },
            onError = { errorMsg ->
                _error.value = errorMsg
            }
        )
    }

    /**
     * Clear error message
     */
    fun clearError() {
        _error.value = null
    }
}
