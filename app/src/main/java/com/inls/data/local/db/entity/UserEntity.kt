package com.inls.data.local.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity representing all registered users in the INLS system.
 * Supports role-based access control (RBAC).
 */
@Entity(
    tableName = "inls_users",
    indices = [
        Index(value = ["userId"], unique = true),
        Index(value = ["phoneNumber"], unique = true),
        Index(value = ["email"], unique = true)
    ]
)
data class UserEntity(
    @PrimaryKey val userId: String,
    val name: String,
    val phoneNumber: String,
    val email: String?,
    val password: String,
    val role: String, // "customer", "driver", "union_admin", "super_admin"
    val unionId: String? = null, // nullable for customers
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    
    // State flags for user experience tracking
    val isLanguageSelected: Boolean = false, // Default to false until user selects language
    val isOnboarded: Boolean = false,
    val isBiometricEnabled: Boolean = false,
    val isLoggedIn: Boolean = false
)
