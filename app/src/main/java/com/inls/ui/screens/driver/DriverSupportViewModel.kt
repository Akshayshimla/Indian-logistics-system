package com.inls.ui.screens.driver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inls.data.model.SupportTicket
import com.inls.data.repository.SupportRepository
import com.inls.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

/**
 * Data class representing a support ticket in the UI
 */
data class SupportTicketUiModel(
    val ticketId: String,
    val subject: String,
    val status: String,
    val date: String
)

/**
 * Data class representing a FAQ item in the UI
 */
data class FaqUiModel(
    val faqId: String,
    val question: String,
    val answer: String
)

/**
 * UI State for the Driver Support Screen
 */
data class DriverSupportUiState(
    val isLoading: Boolean = true,
    val supportTickets: List<SupportTicketUiModel> = emptyList(),
    val faqs: List<FaqUiModel> = emptyList(),
    val isSubmitting: Boolean = false,
    val isTicketSubmitted: Boolean = false,
    val error: String? = null
)

/**
 * ViewModel for the Driver Support Screen
 */
@HiltViewModel
class DriverSupportViewModel @Inject constructor(
    private val supportRepository: SupportRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(DriverSupportUiState())
    val uiState: StateFlow<DriverSupportUiState> = _uiState.asStateFlow()
    
    init {
        loadSupportData()
    }
    
    private fun loadSupportData() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                
                // Get current user
                val currentUser = userRepository.getCurrentUser()
                
                if (currentUser != null) {
                    // Get support tickets for the current user
                    val supportTickets = supportRepository.getSupportTicketsForUser(currentUser.userId)
                    
                    // Get FAQs
                    val faqs = supportRepository.getFaqs()
                    
                    // Format date for display
                    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    
                    // Map to UI models
                    val ticketUiModels = supportTickets.map { ticket ->
                        SupportTicketUiModel(
                            ticketId = ticket.ticketId,
                            subject = ticket.subject,
                            status = ticket.status,
                            date = dateFormat.format(Date(ticket.createdAt))
                        )
                    }.sortedByDescending { ticket ->
                        // Sort by creation date (newest first)
                        supportTickets.find { it.ticketId == ticket.ticketId }?.createdAt ?: 0
                    }
                    
                    // Map FAQs to UI models
                    val faqUiModels = faqs.map { faq ->
                        FaqUiModel(
                            faqId = faq.faqId,
                            question = faq.question,
                            answer = faq.answer
                        )
                    }
                    
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            supportTickets = ticketUiModels,
                            faqs = faqUiModels,
                            error = null
                        )
                    }
                } else {
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            error = "No user found"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        error = "Error loading support data: ${e.message}"
                    )
                }
            }
        }
    }
    
    /**
     * Create a new support ticket
     */
    fun createSupportTicket(subject: String, message: String) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isSubmitting = true) }
                
                // Get current user
                val currentUser = userRepository.getCurrentUser()
                
                if (currentUser != null) {
                    // Create ticket ID
                    val ticketId = "TICKET_${System.currentTimeMillis()}"
                    
                    // Create support ticket
                    val supportTicket = SupportTicket(
                        ticketId = ticketId,
                        userId = currentUser.userId,
                        subject = subject,
                        message = message,
                        status = "OPEN",
                        createdAt = System.currentTimeMillis(),
                        updatedAt = System.currentTimeMillis()
                    )
                    
                    // Save support ticket
                    supportRepository.createSupportTicket(supportTicket)
                    
                    // Format date for display
                    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    
                    // Add new ticket to UI state
                    val newTicket = SupportTicketUiModel(
                        ticketId = ticketId,
                        subject = subject,
                        status = "OPEN",
                        date = dateFormat.format(Date(System.currentTimeMillis()))
                    )
                    
                    _uiState.update { state ->
                        state.copy(
                            isSubmitting = false,
                            isTicketSubmitted = true,
                            supportTickets = listOf(newTicket) + state.supportTickets
                        )
                    }
                    
                    // Reset submission status after a delay
                    kotlinx.coroutines.delay(3000)
                    _uiState.update { it.copy(isTicketSubmitted = false) }
                } else {
                    _uiState.update { 
                        it.copy(
                            isSubmitting = false,
                            error = "No user found"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isSubmitting = false,
                        error = "Error creating support ticket: ${e.message}"
                    )
                }
            }
        }
    }
    
    /**
     * Refresh support data
     */
    fun refreshSupportData() {
        loadSupportData()
    }
}
