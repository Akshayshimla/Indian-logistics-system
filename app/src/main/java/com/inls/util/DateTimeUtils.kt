package com.inls.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Formats a timestamp into a time string (e.g., "10:30 AM")
 */
fun formatTime(timestamp: Long, pattern: String = "h:mm a"): String {
    return SimpleDateFormat(pattern, Locale.getDefault()).format(Date(timestamp))
}

/**
 * Formats a timestamp into a date string (e.g., "Jun 15, 2023")
 */
fun formatDate(timestamp: Long, pattern: String = "MMM d, yyyy"): String {
    return SimpleDateFormat(pattern, Locale.getDefault()).format(Date(timestamp))
}

/**
 * Formats a distance in kilometers to a readable string
 */
fun formatDistance(km: Double): String {
    return if (km < 1) {
        // Show in meters if less than 1km
        "${(km * 1000).toInt()} m"
    } else {
        // Show in km with 1 decimal place
        "%.1f km".format(km)
    }
}

/**
 * Calculates the duration between two timestamps in a human-readable format
 */
fun formatDuration(startTime: Long, endTime: Long? = null): String {
    val end = endTime ?: System.currentTimeMillis()
    val durationMs = end - startTime
    
    val hours = TimeUnit.MILLISECONDS.toHours(durationMs)
    val minutes = TimeUnit.MILLISECONDS.toMinutes(durationMs) % 60
    
    return when {
        hours > 0 -> "${hours}h ${minutes}m"
        minutes > 0 -> "${minutes}m"
        else -> "Just started"
    }
}

/**
 * Converts a timestamp to a relative time string (e.g., "2 hours ago")
 */
fun getRelativeTimeSpan(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    
    return when {
        diff < 0 -> "In the future"
        diff < 60_000 -> "Just now"
        diff < 3_600_000 -> "${TimeUnit.MILLISECONDS.toMinutes(diff)} min ago"
        diff < 86_400_000 -> "${TimeUnit.MILLISECONDS.toHours(diff)} hours ago"
        diff < 30_2400_000 -> "${TimeUnit.MILLISECONDS.toDays(diff)} days ago"
        diff < 315_36000_000 -> "${TimeUnit.MILLISECONDS.toDays(diff) / 30} months ago"
        else -> "${TimeUnit.MILLISECONDS.toDays(diff) / 365} years ago"
    }
}
