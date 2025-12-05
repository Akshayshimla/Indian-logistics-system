package com.inls.ui.screens.driver

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.inls.ui.theme.INLSTheme

/**
 * DriverSupportScreen allows drivers to access support and help resources
 */
@Composable
fun DriverSupportScreen(
    navController: NavController,
    viewModel: DriverSupportViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Scaffold(
        topBar = {
            SmallTopAppBar(
                title = { Text("Support & Help") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        DriverSupportContent(
            modifier = Modifier.padding(paddingValues),
            uiState = uiState,
            onCreateTicket = { subject, message ->
                viewModel.createSupportTicket(subject, message)
            },
            onTicketClick = { ticketId ->
                // In a real app, navigate to ticket details screen
            },
            onFaqClick = { faqId ->
                // In a real app, expand FAQ item or navigate to FAQ details
            }
        )
    }
}

@Composable
fun DriverSupportContent(
    modifier: Modifier = Modifier,
    uiState: DriverSupportUiState,
    onCreateTicket: (String, String) -> Unit,
    onTicketClick: (String) -> Unit,
    onFaqClick: (String) -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        if (uiState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center)
            )
        } else if (uiState.error != null) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Error: ${uiState.error}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Contact Support Section
                item {
                    SupportSectionHeader(title = "Contact Support")
                    
                    ContactSupportCard(
                        onCreateTicket = onCreateTicket,
                        isSubmitting = uiState.isSubmitting,
                        isSuccess = uiState.isTicketSubmitted
                    )
                }
                
                // My Support Tickets Section
                item {
                    SupportSectionHeader(title = "My Support Tickets")
                    
                    if (uiState.supportTickets.isEmpty()) {
                        EmptyStateMessage(
                            message = "You don't have any support tickets yet"
                        )
                    }
                }
                
                items(uiState.supportTickets) { ticket ->
                    SupportTicketItem(
                        ticketId = ticket.ticketId,
                        subject = ticket.subject,
                        status = ticket.status,
                        date = ticket.date,
                        onClick = { onTicketClick(ticket.ticketId) }
                    )
                }
                
                // FAQ Section
                item {
                    SupportSectionHeader(title = "Frequently Asked Questions")
                }
                
                items(uiState.faqs) { faq ->
                    FaqItem(
                        faqId = faq.faqId,
                        question = faq.question,
                        answer = faq.answer,
                        onClick = { onFaqClick(faq.faqId) }
                    )
                }
                
                // Help Resources Section
                item {
                    SupportSectionHeader(title = "Help Resources")
                    
                    HelpResourcesCard()
                }
            }
        }
    }
}

@Composable
fun SupportSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

@Composable
fun ContactSupportCard(
    onCreateTicket: (String, String) -> Unit,
    isSubmitting: Boolean,
    isSuccess: Boolean
) {
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Create Support Ticket",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                label = { Text("Subject") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                label = { Text("Message") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                minLines = 3
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = { onCreateTicket(subject, message) },
                modifier = Modifier.fillMaxWidth(),
                enabled = subject.isNotBlank() && message.isNotBlank() && !isSubmitting && !isSuccess
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(ButtonDefaults.IconSize),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(ButtonDefaults.IconSpacing))
                }
                
                Text(
                    text = when {
                        isSubmitting -> "Submitting..."
                        isSuccess -> "Submitted"
                        else -> "Submit"
                    }
                )
            }
            
            if (isSuccess) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Your ticket has been submitted successfully!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun SupportTicketItem(
    ticketId: String,
    subject: String,
    status: String,
    date: String,
    onClick: () -> Unit
) {
    val statusColor = when (status.lowercase()) {
        "open" -> MaterialTheme.colorScheme.primary
        "in progress" -> MaterialTheme.colorScheme.tertiary
        "resolved" -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.outline
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.SupportAgent,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = subject,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                
                Text(
                    text = "Ticket #$ticketId • $date",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            
            Surface(
                modifier = Modifier
                    .padding(4.dp),
                shape = RoundedCornerShape(16.dp),
                color = statusColor.copy(alpha = 0.1f),
                contentColor = statusColor
            ) {
                Text(
                    text = status,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
fun FaqItem(
    faqId: String,
    question: String,
    answer: String,
    onClick: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                expanded = !expanded
                onClick()
            },
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Help,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Text(
                    text = question,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
                
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        imageVector = if (expanded) 
                            Icons.Default.ExpandLess 
                        else 
                            Icons.Default.ExpandMore,
                        contentDescription = if (expanded) "Collapse" else "Expand"
                    )
                }
            }
            
            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                
                Divider()
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = answer,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
fun HelpResourcesCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            HelpResourceItem(
                icon = Icons.Default.Book,
                title = "User Guide",
                description = "View the complete user guide for drivers"
            )
            
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            
            HelpResourceItem(
                icon = Icons.Default.VideoLibrary,
                title = "Tutorial Videos",
                description = "Watch tutorial videos on how to use the app"
            )
            
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            
            HelpResourceItem(
                icon = Icons.Default.Call,
                title = "Contact Helpline",
                description = "Call our 24/7 driver support helpline"
            )
        }
    }
}

@Composable
fun HelpResourceItem(
    icon: ImageVector,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        
        IconButton(onClick = { /* Open resource */ }) {
            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = "Open"
            )
        }
    }
}

@Composable
fun EmptyStateMessage(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.outline
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DriverSupportScreenPreview() {
    INLSTheme {
        DriverSupportScreen(navController = rememberNavController())
    }
}
