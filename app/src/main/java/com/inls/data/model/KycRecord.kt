package com.inls.data.model

/**
 * Data class representing a KYC (Know Your Customer) record
 */
data class KycRecord(
    val kycId: String = "",
    val userId: String = "",
    val status: String = "NOT_SUBMITTED", // NOT_SUBMITTED, PENDING, APPROVED, REJECTED
    val idProofUrl: String? = null,
    val addressProofUrl: String? = null,
    val driverLicenseUrl: String? = null,
    val vehicleRegistrationUrl: String? = null,
    val submittedAt: Long = 0,
    val updatedAt: Long = 0,
    val verifiedAt: Long? = null,
    val rejectionReason: String? = null
)
