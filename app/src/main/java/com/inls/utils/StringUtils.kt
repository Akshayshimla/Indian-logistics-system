package com.inls.utils

import java.util.Locale

/**
 * Utility class containing string manipulation functions
 */
object StringUtils {
    /**
     * Extension function to capitalize first letter of each word in a string
     * @return String with each word capitalized
     */
    fun String.capitalizeWords(): String {
        return this.split(" ")
            .joinToString(" ") { word ->
                word.replaceFirstChar {
                    if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
                }
            }
    }
}
