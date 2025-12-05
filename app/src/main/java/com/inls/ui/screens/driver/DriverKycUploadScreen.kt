package com.inls.ui.screens.driver

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.inls.R
import com.inls.ui.theme.INLSTheme

/**
 * DriverKycUploadScreen allows drivers to upload their KYC documents
 */
@Composable
fun DriverKycUploadScreen(
    navController: NavController,
    viewModel: DriverKycUploadViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Scaffold(
        topBar = {
            SmallTopAppBar(
                title = { Text("KYC Verification") },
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
        DriverKycUploadContent(
            modifier = Modifier.padding(paddingValues),
            uiState = uiState,
            onUploadIdProof = { viewModel.uploadIdProof() },
            onUploadAddressProof = { viewModel.uploadAddressProof() },
            onUploadDriverLicense = { viewModel.uploadDriverLicense() },
            onUploadVehicleRegistration = { viewModel.uploadVehicleRegistration() },
            onSubmitKyc = { viewModel.submitKyc() }
        )
    }
}

@Composable
fun DriverKycUploadContent(
    modifier: Modifier = Modifier,
    uiState: DriverKycUploadUiState,
    onUploadIdProof: () -> Unit,
    onUploadAddressProof: () -> Unit,
    onUploadDriverLicense: () -> Unit,
    onUploadVehicleRegistration: () -> Unit,
    onSubmitKyc: () -> Unit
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
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Button(onClick = { /* Retry */ }) {
                    Text("Retry")
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // KYC Status Card
                KycStatusCard(kycStatus = uiState.kycStatus)
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Instructions
                Text(
                    text = "Please upload the following documents for KYC verification",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Document Upload Sections
                DocumentUploadItem(
                    title = "ID Proof",
                    description = "Upload a government-issued ID (Aadhar, PAN, Passport)",
                    isUploaded = uiState.idProofUploaded,
                    onUploadClick = onUploadIdProof
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                DocumentUploadItem(
                    title = "Address Proof",
                    description = "Upload a document showing your current address",
                    isUploaded = uiState.addressProofUploaded,
                    onUploadClick = onUploadAddressProof
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                DocumentUploadItem(
                    title = "Driver's License",
                    description = "Upload a valid driver's license",
                    isUploaded = uiState.driverLicenseUploaded,
                    onUploadClick = onUploadDriverLicense
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                DocumentUploadItem(
                    title = "Vehicle Registration",
                    description = "Upload your vehicle registration certificate",
                    isUploaded = uiState.vehicleRegistrationUploaded,
                    onUploadClick = onUploadVehicleRegistration
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Submit Button
                Button(
                    onClick = onSubmitKyc,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = uiState.canSubmit && uiState.kycStatus != "APPROVED"
                ) {
                    Text("Submit for Verification")
                }
                
                if (uiState.isSubmitting) {
                    Spacer(modifier = Modifier.height(16.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Submitting your documents...",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                
                if (uiState.kycStatus == "APPROVED") {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Your KYC has been approved!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun KycStatusCard(kycStatus: String) {
    val (statusText, statusColor, statusIcon) = when (kycStatus.lowercase()) {
        "approved" -> Triple(
            "KYC Approved",
            MaterialTheme.colorScheme.primary,
            Icons.Default.CheckCircle
        )
        "rejected" -> Triple(
            "KYC Rejected",
            MaterialTheme.colorScheme.error,
            Icons.Default.Cancel
        )
        "pending" -> Triple(
            "KYC Under Review",
            MaterialTheme.colorScheme.tertiary,
            Icons.Default.Pending
        )
        else -> Triple(
            "KYC Not Submitted",
            MaterialTheme.colorScheme.outline,
            Icons.Default.Info
        )
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = statusIcon,
                contentDescription = null,
                tint = statusColor,
                modifier = Modifier.size(48.dp)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = statusColor
                )
                
                if (kycStatus.lowercase() == "rejected") {
                    Text(
                        text = "Please reupload your documents",
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else if (kycStatus.lowercase() == "pending") {
                    Text(
                        text = "We'll notify you once verified",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
fun DocumentUploadItem(
    title: String,
    description: String,
    isUploaded: Boolean,
    onUploadClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium
                    )
                    
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                
                if (isUploaded) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Uploaded",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Upload Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (isUploaded) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
                    .border(
                        width = 1.dp,
                        color = if (isUploaded) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .clickable(onClick = onUploadClick),
                contentAlignment = Alignment.Center
            ) {
                if (isUploaded) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.InsertDriveFile,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = "Document Uploaded",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        
                        Text(
                            text = "Tap to change",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Upload,
                            contentDescription = null
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = "Tap to Upload",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DriverKycUploadScreenPreview() {
    INLSTheme {
        DriverKycUploadScreen(navController = rememberNavController())
    }
}
