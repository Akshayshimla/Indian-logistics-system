package com.inls.ui.screens.driver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inls.data.model.KycRecord
import com.inls.data.repository.KycRepository
import com.inls.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * UI State for the Driver KYC Upload Screen
 */
data class DriverKycUploadUiState(
    val isLoading: Boolean = true,
    val kycStatus: String = "NOT_SUBMITTED",
    val idProofUploaded: Boolean = false,
    val addressProofUploaded: Boolean = false,
    val driverLicenseUploaded: Boolean = false,
    val vehicleRegistrationUploaded: Boolean = false,
    val idProofUrl: String? = null,
    val addressProofUrl: String? = null,
    val driverLicenseUrl: String? = null,
    val vehicleRegistrationUrl: String? = null,
    val isSubmitting: Boolean = false,
    val error: String? = null
) {
    val canSubmit: Boolean
        get() = idProofUploaded && addressProofUploaded && 
                driverLicenseUploaded && vehicleRegistrationUploaded
}

/**
 * ViewModel for the Driver KYC Upload Screen
 */
@HiltViewModel
class DriverKycUploadViewModel @Inject constructor(
    private val kycRepository: KycRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(DriverKycUploadUiState())
    val uiState: StateFlow<DriverKycUploadUiState> = _uiState.asStateFlow()
    
    init {
        loadKycStatus()
    }
    
    private fun loadKycStatus() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                
                // Get current user off the main thread
                val currentUser = userRepository.getCurrentUser()
                
                if (currentUser != null) {
                    // Get KYC record in a coroutine
                    val kycRecord = withContext(Dispatchers.IO) {
                        kycRepository.getKycRecordForUser(currentUser.userId)
                    }
                    
                    if (kycRecord != null) {
                        _uiState.update { 
                            it.copy(
                                isLoading = false,
                                kycStatus = kycRecord.status,
                                idProofUploaded = kycRecord.idProofUrl != null,
                                addressProofUploaded = kycRecord.addressProofUrl != null,
                                driverLicenseUploaded = kycRecord.driverLicenseUrl != null,
                                vehicleRegistrationUploaded = kycRecord.vehicleRegistrationUrl != null,
                                idProofUrl = kycRecord.idProofUrl,
                                addressProofUrl = kycRecord.addressProofUrl,
                                driverLicenseUrl = kycRecord.driverLicenseUrl,
                                vehicleRegistrationUrl = kycRecord.vehicleRegistrationUrl,
                                error = null
                            )
                        }
                    } else {
                        _uiState.update { 
                            it.copy(
                                isLoading = false,
                                kycStatus = "NOT_SUBMITTED",
                                error = null
                            )
                        }
                    }
                } else {
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            error = "No user found"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        error = "Error loading KYC status: ${e.message}"
                    )
                }
            }
        }
    }
    
    /**
     * Upload ID Proof document
     * In a real app, this would launch a file picker and upload to storage
     */
    fun uploadIdProof() {
        viewModelScope.launch {
            try {
                // Simulate document upload
                // In a real app, this would involve file picking and cloud storage upload
                val documentUrl = "https://example.com/id_proof_${System.currentTimeMillis()}.jpg"
                
                _uiState.update { 
                    it.copy(
                        idProofUploaded = true,
                        idProofUrl = documentUrl
                    )
                }
                
                // Update KYC record in local database
                updateKycRecord()
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        error = "Error uploading ID proof: ${e.message}"
                    )
                }
            }
        }
    }
    
    /**
     * Upload Address Proof document
     */
    fun uploadAddressProof() {
        viewModelScope.launch {
            try {
                // Simulate document upload
                val documentUrl = "https://example.com/address_proof_${System.currentTimeMillis()}.jpg"
                
                _uiState.update { 
                    it.copy(
                        addressProofUploaded = true,
                        addressProofUrl = documentUrl
                    )
                }
                
                // Update KYC record in local database
                updateKycRecord()
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        error = "Error uploading address proof: ${e.message}"
                    )
                }
            }
        }
    }
    
    /**
     * Upload Driver License document
     */
    fun uploadDriverLicense() {
        viewModelScope.launch {
            try {
                // Simulate document upload
                val documentUrl = "https://example.com/driver_license_${System.currentTimeMillis()}.jpg"
                
                _uiState.update { 
                    it.copy(
                        driverLicenseUploaded = true,
                        driverLicenseUrl = documentUrl
                    )
                }
                
                // Update KYC record in local database
                updateKycRecord()
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        error = "Error uploading driver license: ${e.message}"
                    )
                }
            }
        }
    }
    
    /**
     * Upload Vehicle Registration document
     */
    fun uploadVehicleRegistration() {
        viewModelScope.launch {
            try {
                // Simulate document upload
                val documentUrl = "https://example.com/vehicle_reg_${System.currentTimeMillis()}.jpg"
                
                _uiState.update { 
                    it.copy(
                        vehicleRegistrationUploaded = true,
                        vehicleRegistrationUrl = documentUrl
                    )
                }
                
                // Update KYC record in local database
                updateKycRecord()
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        error = "Error uploading vehicle registration: ${e.message}"
                    )
                }
            }
        }
    }
    
    /**
     * Update KYC record in local database
     */
    private suspend fun updateKycRecord() {
        try {
            val currentUser = userRepository.getCurrentUser()
            
            if (currentUser != null) {
                val existingRecord = kycRepository.getKycRecordForUser(currentUser.userId)
                
                val kycRecord = KycRecord(
                    kycId = existingRecord?.kycId ?: "KYC_${System.currentTimeMillis()}",
                    userId = currentUser.userId,
                    status = existingRecord?.status ?: "NOT_SUBMITTED",
                    idProofUrl = _uiState.value.idProofUrl,
                    addressProofUrl = _uiState.value.addressProofUrl,
                    driverLicenseUrl = _uiState.value.driverLicenseUrl,
                    vehicleRegistrationUrl = _uiState.value.vehicleRegistrationUrl,
                    submittedAt = existingRecord?.submittedAt ?: 0,
                    updatedAt = System.currentTimeMillis()
                )
                
                kycRepository.saveKycRecord(kycRecord)
            }
        } catch (e: Exception) {
            _uiState.update { 
                it.copy(
                    error = "Error updating KYC record: ${e.message}"
                )
            }
        }
    }
    
    /**
     * Submit KYC for verification
     */
    fun submitKyc() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isSubmitting = true) }
                
                val currentUser = userRepository.getCurrentUser()
                
                if (currentUser != null) {
                    val existingRecord = kycRepository.getKycRecordForUser(currentUser.userId)
                    
                    val kycRecord = KycRecord(
                        kycId = existingRecord?.kycId ?: "KYC_${System.currentTimeMillis()}",
                        userId = currentUser.userId,
                        status = "PENDING", // Change status to PENDING
                        idProofUrl = _uiState.value.idProofUrl,
                        addressProofUrl = _uiState.value.addressProofUrl,
                        driverLicenseUrl = _uiState.value.driverLicenseUrl,
                        vehicleRegistrationUrl = _uiState.value.vehicleRegistrationUrl,
                        submittedAt = System.currentTimeMillis(),
                        updatedAt = System.currentTimeMillis()
                    )
                    
                    kycRepository.saveKycRecord(kycRecord)
                    
                    // In a real app, we would also:
                    // 1. Upload documents to a secure cloud storage
                    // 2. Create a KYC verification request in the backend
                    // 3. Notify the admin about the new KYC submission
                    
                    _uiState.update { 
                        it.copy(
                            isSubmitting = false,
                            kycStatus = "PENDING"
                        )
                    }
                } else {
                    _uiState.update { 
                        it.copy(
                            isSubmitting = false,
                            error = "No user found"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isSubmitting = false,
                        error = "Error submitting KYC: ${e.message}"
                    )
                }
            }
        }
    }
}
