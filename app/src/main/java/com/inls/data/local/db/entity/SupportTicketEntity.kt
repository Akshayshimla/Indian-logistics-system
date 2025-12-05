package com.inls.data.local.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Support tickets filed by any user role for disputes, issues, or assistance.
 */
@Entity(
    tableName = "inls_support_tickets",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class, 
            parentColumns = ["userId"], 
            childColumns = ["submittedBy"], 
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("submittedBy"),
        Index(value = ["ticketId"], unique = true)
    ]
)
data class SupportTicketEntity(
    @PrimaryKey val ticketId: String,
    val submittedBy: String,
    val role: String, // customer, driver, union_admin
    val issueCategory: String, // delivery, payment, technical, other
    val message: String,
    val status: String = "open", // open, resolved, escalated, closed
    val response: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val resolvedAt: Long? = null
)
