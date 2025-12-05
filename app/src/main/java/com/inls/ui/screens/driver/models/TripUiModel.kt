package com.inls.ui.screens.driver.models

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
