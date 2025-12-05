package com.inls.data.local.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Represents a shipment booking made by a customer, including pickup and drop details.
 */
@Entity(
    tableName = "inls_shipments",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class, 
            parentColumns = ["userId"], 
            childColumns = ["customerId"], 
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UnionEntity::class,
            parentColumns = ["unionId"], 
            childColumns = ["assignedUnionId"], 
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("customerId"), 
        Index("assignedUnionId"),
        Index(value = ["shipmentId"], unique = true)
    ]
)
data class ShipmentEntity(
    @PrimaryKey val shipmentId: String,
    val customerId: String,
    val assignedUnionId: String?,
    val goodsType: String,
    val weightKg: Double,
    val pickupAddress: String,
    val deliveryAddress: String,
    val status: String, // unassigned, assigned, in_transit, delivered, cancelled
    val bookingTime: Long = System.currentTimeMillis(),
    val expectedDelivery: Long? = null
)
