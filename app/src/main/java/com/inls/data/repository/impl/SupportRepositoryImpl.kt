package com.inls.data.repository.impl

import com.inls.data.model.Faq
import com.inls.data.model.SupportTicket
import com.inls.data.repository.SupportRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of SupportRepository
 */
@Singleton
class SupportRepositoryImpl @Inject constructor() : SupportRepository {
    
    private val supportTickets = mutableListOf<SupportTicket>()
    private val faqs = mutableListOf<Faq>()
    
    init {
        // Initialize with sample data for development
        supportTickets.add(
            SupportTicket(
                ticketId = "ticket_1",
                userId = "driver_1",
                subject = "Payment not received",
                message = "I completed trip #trip_3 but haven't received the payment yet.",
                status = "OPEN",
                createdAt = System.currentTimeMillis() - 86400000, // 1 day ago
                updatedAt = System.currentTimeMillis() - 86400000
            )
        )
        
        supportTickets.add(
            SupportTicket(
                ticketId = "ticket_2",
                userId = "driver_1",
                subject = "App crashing during navigation",
                message = "The app crashes when I try to use the navigation feature.",
                status = "IN PROGRESS",
                createdAt = System.currentTimeMillis() - 172800000, // 2 days ago
                updatedAt = System.currentTimeMillis() - 43200000, // 12 hours ago
                responseMessage = "We're investigating this issue. Could you please provide your device model and Android version?",
                responseTimestamp = System.currentTimeMillis() - 43200000
            )
        )
        
        supportTickets.add(
            SupportTicket(
                ticketId = "ticket_3",
                userId = "driver_1",
                subject = "KYC verification taking too long",
                message = "I submitted my KYC documents 3 days ago but they're still pending verification.",
                status = "RESOLVED",
                createdAt = System.currentTimeMillis() - 259200000, // 3 days ago
                updatedAt = System.currentTimeMillis() - 172800000, // 2 days ago
                responseMessage = "Your KYC documents have been verified successfully. Thank you for your patience.",
                responseTimestamp = System.currentTimeMillis() - 172800000
            )
        )
        
        // Add sample FAQs
        faqs.add(
            Faq(
                faqId = "faq_1",
                question = "How do I update my profile information?",
                answer = "You can update your profile information by going to the Profile screen from the main menu and tapping on the Edit button.",
                category = "PROFILE",
                order = 1
            )
        )
        
        faqs.add(
            Faq(
                faqId = "faq_2",
                question = "How do I view my earnings?",
                answer = "You can view your earnings by going to the Earnings screen from the main menu. You can filter your earnings by day, week, or month.",
                category = "EARNINGS",
                order = 2
            )
        )
        
        faqs.add(
            Faq(
                faqId = "faq_3",
                question = "What documents are required for KYC verification?",
                answer = "For KYC verification, you need to provide your ID proof (Aadhaar card, PAN card, or voter ID), address proof (utility bill, bank statement), driver's license, and vehicle registration certificate.",
                category = "KYC",
                order = 3
            )
        )
        
        faqs.add(
            Faq(
                faqId = "faq_4",
                question = "How do I mark a trip as complete?",
                answer = "Once you've reached the destination, go to the Trip Details screen and tap on the 'Mark as Complete' button. You'll need to confirm the delivery and may need to upload proof of delivery.",
                category = "TRIPS",
                order = 4
            )
        )
        
        faqs.add(
            Faq(
                faqId = "faq_5",
                question = "How do I contact customer support?",
                answer = "You can contact customer support by going to the Support screen from the main menu and creating a new support ticket. Our support team will respond to your query as soon as possible.",
                category = "SUPPORT",
                order = 5
            )
        )
    }
    
    override suspend fun getSupportTicketsForUser(userId: String): List<SupportTicket> {
        return supportTickets.filter { it.userId == userId }
    }
    
    override suspend fun getSupportTicketById(ticketId: String): SupportTicket? {
        return supportTickets.find { it.ticketId == ticketId }
    }
    
    override suspend fun createSupportTicket(supportTicket: SupportTicket) {
        supportTickets.add(supportTicket)
    }
    
    override suspend fun updateSupportTicket(supportTicket: SupportTicket) {
        val index = supportTickets.indexOfFirst { it.ticketId == supportTicket.ticketId }
        if (index != -1) {
            supportTickets[index] = supportTicket
        }
    }
    
    override suspend fun deleteSupportTicket(ticketId: String) {
        supportTickets.removeIf { it.ticketId == ticketId }
    }
    
    override suspend fun getFaqs(): List<Faq> {
        return faqs
    }
    
    override suspend fun getFaqById(faqId: String): Faq? {
        return faqs.find { it.faqId == faqId }
    }
}
