package com.inls.data.local.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Stores the KYC documents submitted by users (drivers, union admins, etc.)
 */
@Entity(
    tableName = "inls_kyc_records",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["kycId"], unique = true),
        Index(value = ["userId"], unique = true)
    ]
)
data class KycRecordEntity(
    @PrimaryKey val kycId: String,
    val userId: String,
    val aadharImageUri: String,
    val panImageUri: String,
    val licenseImageUri: String?,
    val vehicleRcUri: String?,
    val unionRegistrationProofUri: String?,
    val status: String = "pending", // "approved", "rejected"
    val rejectionReason: String? = null,
    val submittedAt: Long = System.currentTimeMillis()
)
