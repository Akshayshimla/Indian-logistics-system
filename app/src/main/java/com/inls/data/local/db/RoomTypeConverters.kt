package com.inls.data.local.db

import androidx.room.TypeConverter
import com.inls.data.model.UserRole

/**
 * Type converters for Room database.
 * Handles conversion between complex types and primitive types that Room can store.
 */
class RoomTypeConverters {
    
    /**
     * Converts UserRole enum to String for storage in database.
     */
    @TypeConverter
    fun fromUserRole(role: UserRole?): String? {
        return role?.name
    }
    
    /**
     * Converts String to UserRole enum when reading from database.
     */
    @TypeConverter
    fun toUserRole(roleName: String?): UserRole? {
        return roleName?.let { UserRole.valueOf(it) }
    }
}
