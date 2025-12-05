package com.inls.data.local.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Stores login session and tokens for offline sync and authentication continuity.
 */
@Entity(
    tableName = "inls_login_sessions",
    indices = [
        Index(value = ["sessionId"], unique = true),
        Index(value = ["userId"], unique = true)
    ]
)
data class LoginSessionEntity(
    @PrimaryKey val sessionId: String,
    val userId: String,
    val authToken: String,
    val refreshToken: String?,
    val createdAt: Long = System.currentTimeMillis(),
    val expiresAt: Long = System.currentTimeMillis() + (24 * 60 * 60 * 1000) // 24 hours from now
)
