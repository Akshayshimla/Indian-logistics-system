package com.inls.data.model

/**
 * Data class representing a user in the system
 */
data class User(
    val id: String,
    val email: String,
    val name: String,
    val phone: String,
    val role: UserRole,
    val profilePictureUrl: String? = null,
    val isVerified: Boolean = false,
    val preferredLanguage: String = "en",
    
    // Additional fields to match ViewModel expectations
    val firstName: String = name.split(" ").firstOrNull() ?: "",
    val lastName: String = name.split(" ").drop(1).joinToString(" "),
    val phoneNumber: String = phone
)

/**
 * Enum representing the different user roles in the system
 */
enum class UserRole {
    CUSTOMER,
    DRIVER,
    UNION_ADMIN,
    SUPER_ADMIN
}
