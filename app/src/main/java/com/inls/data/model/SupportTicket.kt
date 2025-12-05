package com.inls.data.model

/**
 * Data class representing a support ticket
 */
data class SupportTicket(
    val ticketId: String,
    val userId: String,
    val subject: String,
    val message: String,
    val status: String,
    val createdAt: Long,
    val updatedAt: Long,
    val responseMessage: String? = null,
    val responseTimestamp: Long? = null
)
