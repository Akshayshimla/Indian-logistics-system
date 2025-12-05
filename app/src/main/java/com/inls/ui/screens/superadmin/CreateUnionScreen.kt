package com.inls.ui.screens.superadmin

import android.util.Patterns
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.inls.data.local.db.entity.UnionEntity
import com.inls.ui.components.common.LoadingOverlay
import com.inls.ui.theme.INLSTheme
import com.inls.ui.viewmodels.SuperAdminViewModel
import kotlinx.coroutines.launch
import java.util.*

/**
 * CreateUnionScreen allows Super Admins to register a new truck union on the platform.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateUnionScreen(
    navController: NavController,
    viewModel: SuperAdminViewModel = hiltViewModel()
) {
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    var unionName by remember { mutableStateOf("") }
    var registrationId by remember { mutableStateOf("") }
    var adminName by remember { mutableStateOf("") }
    var contactNumber by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var region by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    
    // Form validation state
    var nameError by remember { mutableStateOf<String?>(null) }
    var registrationError by remember { mutableStateOf<String?>(null) }
    var adminNameError by remember { mutableStateOf<String?>(null) }
    var contactError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var regionError by remember { mutableStateOf<String?>(null) }
    
    // Show error message if there is one
    LaunchedEffect(key1 = error) {
        error?.let {
            scope.launch {
                snackBarHostState.showSnackbar(
                    message = it,
                    actionLabel = "Dismiss"
                )
                viewModel.clearError()
            }
        }
    }
    
    // Validate form fields
    fun validateForm(): Boolean {
        var isValid = true
        
        if (unionName.isBlank()) {
            nameError = "Union name is required"
            isValid = false
        } else {
            nameError = null
        }
        
        if (registrationId.isBlank()) {
            registrationError = "Registration ID is required"
            isValid = false
        } else {
            registrationError = null
        }
        
        if (adminName.isBlank()) {
            adminNameError = "Admin name is required"
            isValid = false
        } else {
            adminNameError = null
        }
        
        if (contactNumber.isBlank()) {
            contactError = "Contact number is required"
            isValid = false
        } else if (!contactNumber.matches(Regex("^[0-9]{10}$"))) {
            contactError = "Enter a valid 10-digit contact number"
            isValid = false
        } else {
            contactError = null
        }
        
        if (email.isBlank()) {
            emailError = "Email is required"
            isValid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailError = "Enter a valid email address"
            isValid = false
        } else {
            emailError = null
        }
        
        if (region.isBlank()) {
            regionError = "Region is required"
            isValid = false
        } else {
            regionError = null
        }
        
        return isValid
    }
    
    // Create a new union
    fun createUnion() {
        if (validateForm()) {
            val newUnion = UnionEntity(
                unionId = UUID.randomUUID().toString(),
                name = unionName,
                registrationId = registrationId,
                adminName = adminName,
                contactNumber = contactNumber,
                email = email,
                region = region,
                address = address,
                city = address.split(",").firstOrNull()?.trim() ?: region,
                state = region,
                description = description.ifEmpty { null },
                status = "pending",
                memberCount = 0,
                activeTrips = 0,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            
            viewModel.createUnion(
                name = newUnion.name,
                adminName = newUnion.adminName,
                contactNumber = newUnion.contactNumber,
                email = newUnion.email,
                registrationId = newUnion.registrationId,
                region = newUnion.region,
                address = newUnion.address,
                description = newUnion.description,
                onSuccess = {
                    scope.launch {
                        snackBarHostState.showSnackbar("Union created successfully")
                    }
                    navController.navigateUp()
                },
                onError = { errorMsg ->
                    scope.launch {
                        snackBarHostState.showSnackbar(errorMsg)
                    }
                },
            )
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create New Union") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackBarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Union Information",
                    style = MaterialTheme.typography.titleLarge
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Union Name
                OutlinedTextField(
                    value = unionName,
                    onValueChange = { unionName = it },
                    label = { Text("Union Name") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = nameError != null,
                    supportingText = { nameError?.let { Text(it) } },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Business,
                            contentDescription = null
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Next
                    ),
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Registration ID
                OutlinedTextField(
                    value = registrationId,
                    onValueChange = { registrationId = it },
                    label = { Text("Registration ID") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = registrationError != null,
                    supportingText = { registrationError?.let { Text(it) } },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Badge,
                            contentDescription = null
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Next
                    ),
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "Admin Information",
                    style = MaterialTheme.typography.titleLarge
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Admin Name
                OutlinedTextField(
                    value = adminName,
                    onValueChange = { adminName = it },
                    label = { Text("Admin Name") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = adminNameError != null,
                    supportingText = { adminNameError?.let { Text(it) } },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Next
                    ),
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Contact Number
                OutlinedTextField(
                    value = contactNumber,
                    onValueChange = { contactNumber = it },
                    label = { Text("Contact Number") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = contactError != null,
                    supportingText = { contactError?.let { Text(it) } },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = null
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Next
                    ),
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Email
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = emailError != null,
                    supportingText = { emailError?.let { Text(it) } },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = null
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "Location Information",
                    style = MaterialTheme.typography.titleLarge
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Region
                OutlinedTextField(
                    value = region,
                    onValueChange = { region = it },
                    label = { Text("Region") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = regionError != null,
                    supportingText = { regionError?.let { Text(it) } },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Next
                    ),
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Address
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Address (Optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = null
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Next
                    ),
                    minLines = 2,
                    maxLines = 3
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Description
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (Optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Done
                    ),
                    minLines = 3,
                    maxLines = 5
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Create Button
                Button(
                    onClick = { createUnion() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Create Union")
                }
                
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            if (isLoading) {
                LoadingOverlay()
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CreateUnionScreenPreview() {
    INLSTheme {
        CreateUnionScreen(navController = rememberNavController())
    }
}
