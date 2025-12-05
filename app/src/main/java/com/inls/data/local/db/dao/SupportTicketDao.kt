package com.inls.data.local.db.dao

import androidx.room.*
import com.inls.data.local.db.entity.SupportTicketEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SupportTicketDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun createTicket(ticket: SupportTicketEntity)

    @Query("SELECT * FROM inls_support_tickets WHERE submittedBy = :userId")
    fun getTicketsByUser(userId: String): Flow<List<SupportTicketEntity>>
    
    @Query("SELECT * FROM inls_support_tickets WHERE ticketId = :ticketId")
    suspend fun getTicketById(ticketId: String): SupportTicketEntity?
    
    @Query("SELECT * FROM inls_support_tickets WHERE status = :status")
    fun getTicketsByStatus(status: String): Flow<List<SupportTicketEntity>>
    
    @Query("SELECT * FROM inls_support_tickets WHERE role = :role")
    fun getTicketsByRole(role: String): Flow<List<SupportTicketEntity>>

    @Query("UPDATE inls_support_tickets SET status = :status, response = :response, resolvedAt = :resolvedAt WHERE ticketId = :ticketId")
    suspend fun resolveTicket(ticketId: String, status: String, response: String?, resolvedAt: Long)
    
    @Query("UPDATE inls_support_tickets SET status = :status WHERE ticketId = :ticketId")
    suspend fun updateTicketStatus(ticketId: String, status: String)
    
    @Query("DELETE FROM inls_support_tickets WHERE ticketId = :ticketId")
    suspend fun deleteTicket(ticketId: String)
    
    @Query("SELECT COUNT(*) FROM inls_support_tickets WHERE status = 'open'")
    suspend fun getOpenTicketsCount(): Int
}
