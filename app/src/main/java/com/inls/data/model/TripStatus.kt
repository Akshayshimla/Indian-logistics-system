package com.inls.data.model

/**
 * Represents the possible statuses of a trip in the INLS system.
 */
enum class TripStatus(val value: String) {
    PENDING("pending"),
    IN_PROGRESS("in_progress"),
    COMPLETED("completed"),
    CANCELLED("cancelled");

    companion object {
        /**
         * Converts a string value to the corresponding TripStatus enum.
         * @param value The string value to convert
         * @return The matching TripStatus or null if no match is found
         */
        fun fromValue(value: String): TripStatus? {
            return values().find { it.value.equals(value, ignoreCase = true) }
        }
    }

    /**
     * Returns the display name of the status in a user-friendly format.
     */
    fun toDisplayString(): String {
        return value.replace("_", " ").replaceFirstChar { it.uppercase() }
    }
}
