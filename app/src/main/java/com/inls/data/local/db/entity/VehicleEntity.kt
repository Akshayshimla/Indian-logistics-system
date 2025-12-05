package com.inls.data.local.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Vehicles registered under a union, used in trip assignments.
 */
@Entity(
    tableName = "inls_vehicles",
    foreignKeys = [
        ForeignKey(
            entity = UnionEntity::class, 
            parentColumns = ["unionId"], 
            childColumns = ["unionId"], 
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("unionId"),
        Index(value = ["vehicleId"], unique = true),
        Index(value = ["registrationNumber"], unique = true)
    ]
)
data class VehicleEntity(
    @PrimaryKey val vehicleId: String,
    val unionId: String,
    val registrationNumber: String,
    val model: String,
    val type: String, // tanker, container, trailer, etc.
    val capacityTons: Double,
    val isActive: Boolean = true
)
