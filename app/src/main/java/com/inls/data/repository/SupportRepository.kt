package com.inls.data.repository

import com.inls.data.model.Faq
import com.inls.data.model.SupportTicket

/**
 * Repository interface for support-related operations
 */
interface SupportRepository {
    
    /**
     * Get all support tickets for a specific user
     * @param userId The ID of the user
     * @return List of support tickets for the user
     */
    suspend fun getSupportTicketsForUser(userId: String): List<SupportTicket>
    
    /**
     * Get support ticket by ID
     * @param ticketId The ID of the support ticket
     * @return The support ticket or null if not found
     */
    suspend fun getSupportTicketById(ticketId: String): SupportTicket?
    
    /**
     * Create a new support ticket
     * @param supportTicket The support ticket to create
     */
    suspend fun createSupportTicket(supportTicket: SupportTicket)
    
    /**
     * Update an existing support ticket
     * @param supportTicket The support ticket to update
     */
    suspend fun updateSupportTicket(supportTicket: SupportTicket)
    
    /**
     * Delete a support ticket
     * @param ticketId The ID of the support ticket to delete
     */
    suspend fun deleteSupportTicket(ticketId: String)
    
    /**
     * Get all FAQs
     * @return List of FAQs
     */
    suspend fun getFaqs(): List<Faq>
    
    /**
     * Get FAQ by ID
     * @param faqId The ID of the FAQ
     * @return The FAQ or null if not found
     */
    suspend fun getFaqById(faqId: String): Faq?
}
