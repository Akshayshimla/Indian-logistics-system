package com.inls.data.model

/**
 * Data class representing a vehicle
 */
data class Vehicle(
    val vehicleId: String = "",
    val driverId: String = "",
    val registrationNumber: String = "",
    val make: String = "",
    val model: String = "",
    val year: Int = 0,
    val type: String = "",
    val capacity: Double = 0.0,
    val status: String = "INACTIVE", // ACTIVE, INACTIVE, MAINTENANCE
    val insuranceExpiryDate: Long = 0L,
    val pollutionCertificateExpiryDate: Long = 0L,
    val fitnessExpiryDate: Long = 0L,
    val lastMaintenanceDate: Long? = null,
    val nextMaintenanceDate: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
