//package com.inls.ui.screens.global
//
//import androidx.compose.ui.test.*
//import androidx.compose.ui.test.junit4.createComposeRule
//import androidx.navigation.NavController
//import com.inls.data.model.User
//import com.inls.data.model.UserRole
//import com.inls.ui.navigation.NavRoutes
//import com.inls.ui.theme.INLSTheme
//import com.inls.ui.viewmodels.AuthViewModel
//import com.inls.viewmodel.*
//import kotlinx.coroutines.flow.MutableStateFlow
//import org.junit.Before
//import org.junit.Rule
//import org.junit.Test
//import org.mockito.kotlin.*
//
//class LoginScreenTest {
//
//    @get:Rule
//    val composeTestRule = createComposeRule()
//
//    // Mock ViewModel
//    private lateinit var mockViewModel: AuthViewModel
//
//    // Mock NavController
//    private lateinit var mockNavController: NavController
//
//    // StateFlows for ViewModel
//    private val loginStateFlow = MutableStateFlow<LoginState>(LoginState.Idle)
//    private val phoneAuthStateFlow = MutableStateFlow<PhoneAuthState>(PhoneAuthState.Idle)
//    private val otpVerificationStateFlow = MutableStateFlow<OtpVerificationState>(OtpVerificationState.Idle)
//    private val biometricEnabledFlow = MutableStateFlow(false)
//
//    @Before
//    fun setup() {
//        // Setup mock ViewModel
//        mockViewModel = mock {
//            on { loginState } doReturn loginStateFlow
//            on { phoneAuthState } doReturn phoneAuthStateFlow
//            on { otpVerificationState } doReturn otpVerificationStateFlow
//            on { biometricEnabled } doReturn biometricEnabledFlow
//        }
//
//        // Setup mock NavController
//        mockNavController = mock()
//    }
//
//    @Test
//    fun testToggleBetweenPhoneAndEmailLogin() {
//        // Set up the compose test rule with the LoginScreen
//        composeTestRule.setContent {
//            INLSTheme {
//                LoginScreen(
//                    navController = mockNavController,
//                    viewModel = mockViewModel
//                )
//            }
//        }
//
//        // Initially, email login should be selected
//        composeTestRule.onNodeWithText("Email & Password").assertIsSelected()
//
//        // Email and password fields should be visible
//        composeTestRule.onNodeWithText("Email").assertIsDisplayed()
//        composeTestRule.onNodeWithText("Password").assertIsDisplayed()
//
//        // Click on Phone Number tab
//        composeTestRule.onNodeWithText("Phone Number").performClick()
//
//        // Phone Number tab should be selected
//        composeTestRule.onNodeWithText("Phone Number").assertIsSelected()
//
//        // Phone number field should be visible
//        composeTestRule.onNodeWithText("Phone Number").assertIsDisplayed()
//        composeTestRule.onNodeWithText("Send OTP").assertIsDisplayed()
//
//        // Email and password fields should not be visible
//        composeTestRule.onNodeWithText("Email").assertDoesNotExist()
//        composeTestRule.onNodeWithText("Password").assertDoesNotExist()
//    }
//
//    @Test
//    fun testValidateEmptyFieldsAndShowError() {
//        // Set up the compose test rule with the LoginScreen
//        composeTestRule.setContent {
//            INLSTheme {
//                LoginScreen(
//                    navController = mockNavController,
//                    viewModel = mockViewModel
//                )
//            }
//        }
//
//        // Initially, the login button should be disabled
//        composeTestRule.onNodeWithText("Login").assertIsNotEnabled()
//
//        // Enter email but no password
//        composeTestRule.onNodeWithText("Email").performTextInput("test@example.com")
//        composeTestRule.onNodeWithText("Login").assertIsNotEnabled()
//
//        // Enter password
//        composeTestRule.onNodeWithText("Password").performTextInput("password")
//
//        // Now login button should be enabled
//        composeTestRule.onNodeWithText("Login").assertIsEnabled()
//
//        // Switch to phone tab
//        composeTestRule.onNodeWithText("Phone Number").performClick()
//
//        // Send OTP button should be disabled initially
//        composeTestRule.onNodeWithText("Send OTP").assertIsNotEnabled()
//
//        // Enter phone number
//        composeTestRule.onNodeWithText("Phone Number").performTextInput("+1234567890")
//
//        // Send OTP button should be enabled
//        composeTestRule.onNodeWithText("Send OTP").assertIsEnabled()
//    }
//
//    @Test
//    fun testCallFirebaseAuthCorrectly() {
//        // Set up the compose test rule with the LoginScreen
//        composeTestRule.setContent {
//            INLSTheme {
//                LoginScreen(
//                    navController = mockNavController,
//                    viewModel = mockViewModel
//                )
//            }
//        }
//
//        // Enter email and password
//        composeTestRule.onNodeWithText("Email").performTextInput("test@example.com")
//        composeTestRule.onNodeWithText("Password").performTextInput("password")
//
//        // Click login button
//        composeTestRule.onNodeWithText("Login").performClick()
//
//        // Verify that the login method was called with correct parameters
//        verify(mockViewModel).login("test@example.com", "password")
//
//        // Switch to phone tab
//        composeTestRule.onNodeWithText("Phone Number").performClick()
//
//        // Enter phone number
//        composeTestRule.onNodeWithText("Phone Number").performTextInput("+1234567890")
//
//        // Click send OTP button
//        composeTestRule.onNodeWithText("Send OTP").performClick()
//
//        // Verify that the startPhoneNumberVerification method was called with correct parameter
//        verify(mockViewModel).startPhoneNumberVerification("+1234567890")
//
//        // Simulate OTP sent
//        phoneAuthStateFlow.value = PhoneAuthState.CodeSent
//        composeTestRule.waitForIdle()
//
//        // OTP field should be visible now
//        composeTestRule.onNodeWithText("OTP Code").assertIsDisplayed()
//
//        // Enter OTP
//        composeTestRule.onNodeWithText("OTP Code").performTextInput("123456")
//
//        // Click verify OTP button
//        composeTestRule.onNodeWithText("Verify OTP").performClick()
//
//        // Verify that the verifyPhoneNumberWithCode method was called with correct parameter
//        verify(mockViewModel).verifyPhoneNumberWithCode("123456")
//    }
//
//    @Test
//    fun testRedirectToCorrectHomeScreenByRole() {
//        // Set up the compose test rule with the LoginScreen
//        composeTestRule.setContent {
//            INLSTheme {
//                LoginScreen(
//                    navController = mockNavController,
//                    viewModel = mockViewModel
//                )
//            }
//        }
//
//        // Test Customer role
//        val customerUser = User("1", "customer@example.com", "Customer", "+1234567890", UserRole.CUSTOMER)
//        loginStateFlow.value = LoginState.Success(customerUser)
//        composeTestRule.waitForIdle()
//
//        // Verify navigation to Customer Home
//        verify(mockNavController).navigate(NavRoutes.CustomerHome.route)
//
//        // Reset
//        loginStateFlow.value = LoginState.Idle
//        clearInvocations(mockNavController)
//
//        // Test Driver role
//        val driverUser = User("2", "driver@example.com", "Driver", "+1234567890", UserRole.DRIVER)
//        loginStateFlow.value = LoginState.Success(driverUser)
//        composeTestRule.waitForIdle()
//
//        // Verify navigation to Driver Home
//        verify(mockNavController).navigate(NavRoutes.DriverHome.route)
//
//        // Reset
//        loginStateFlow.value = LoginState.Idle
//        clearInvocations(mockNavController)
//
//        // Test Admin role
//        val adminUser = User("3", "admin@example.com", "Admin", "+1234567890", UserRole.UNION_ADMIN)
//        loginStateFlow.value = LoginState.Success(adminUser)
//        composeTestRule.waitForIdle()
//
//        // Verify navigation to Admin Dashboard
//        verify(mockNavController).navigate(NavRoutes.AdminDashboard.route)
//
//        // Reset
//        loginStateFlow.value = LoginState.Idle
//        clearInvocations(mockNavController)
//
//        // Test Super Admin role
//        val superAdminUser = User("4", "superadmin@example.com", "Super Admin", "+1234567890", UserRole.SUPER_ADMIN)
//        loginStateFlow.value = LoginState.Success(superAdminUser)
//        composeTestRule.waitForIdle()
//
//        // Verify navigation to Super Admin Panel
//        verify(mockNavController).navigate(NavRoutes.SuperAdminPanel.route)
//    }
//
//    @Test
//    fun testHandleBiometricPromptIfEnabled() {
//        // Enable biometric
//        biometricEnabledFlow.value = true
//
//        // Set up the compose test rule with the LoginScreen
//        composeTestRule.setContent {
//            INLSTheme {
//                LoginScreen(
//                    navController = mockNavController,
//                    viewModel = mockViewModel
//                )
//            }
//        }
//
//        // Biometric prompt should be displayed
//        composeTestRule.onNodeWithText("Biometric Login").assertIsDisplayed()
//
//        // Click "Use Biometric" button
//        composeTestRule.onNodeWithText("Use Biometric").performClick()
//
//        // Verify that authenticateWithBiometrics was called
//        verify(mockViewModel).authenticateWithBiometrics()
//    }
//
//    @Test
//    fun testHandleWrongOTP() {
//        // Set up the compose test rule with the LoginScreen
//        composeTestRule.setContent {
//            INLSTheme {
//                LoginScreen(
//                    navController = mockNavController,
//                    viewModel = mockViewModel
//                )
//            }
//        }
//
//        // Switch to phone tab
//        composeTestRule.onNodeWithText("Phone Number").performClick()
//
//        // Enter phone number
//        composeTestRule.onNodeWithText("Phone Number").performTextInput("+1234567890")
//
//        // Click send OTP button
//        composeTestRule.onNodeWithText("Send OTP").performClick()
//
//        // Simulate OTP sent
//        phoneAuthStateFlow.value = PhoneAuthState.CodeSent
//        composeTestRule.waitForIdle()
//
//        // Enter OTP
//        composeTestRule.onNodeWithText("OTP Code").performTextInput("123456")
//
//        // Click verify OTP button
//        composeTestRule.onNodeWithText("Verify OTP").performClick()
//
//        // Simulate wrong OTP error
//        otpVerificationStateFlow.value = OtpVerificationState.Error("Invalid verification code")
//        composeTestRule.waitForIdle()
//
//        // Error message should be displayed
//        composeTestRule.onNodeWithText("Invalid verification code").assertIsDisplayed()
//    }
//
//    @Test
//    fun testHandleExpiredOTP() {
//        // Set up the compose test rule with the LoginScreen
//        composeTestRule.setContent {
//            INLSTheme {
//                LoginScreen(
//                    navController = mockNavController,
//                    viewModel = mockViewModel
//                )
//            }
//        }
//
//        // Switch to phone tab
//        composeTestRule.onNodeWithText("Phone Number").performClick()
//
//        // Enter phone number
//        composeTestRule.onNodeWithText("Phone Number").performTextInput("+1234567890")
//
//        // Click send OTP button
//        composeTestRule.onNodeWithText("Send OTP").performClick()
//
//        // Simulate OTP sent
//        phoneAuthStateFlow.value = PhoneAuthState.CodeSent
//        composeTestRule.waitForIdle()
//
//        // Enter OTP
//        composeTestRule.onNodeWithText("OTP Code").performTextInput("123456")
//
//        // Click verify OTP button
//        composeTestRule.onNodeWithText("Verify OTP").performClick()
//
//        // Simulate expired OTP error
//        otpVerificationStateFlow.value = OtpVerificationState.Error("The SMS code has expired")
//        composeTestRule.waitForIdle()
//
//        // Error message should be displayed
//        composeTestRule.onNodeWithText("The SMS code has expired").assertIsDisplayed()
//
//        // Click resend OTP
//        composeTestRule.onNodeWithText("Resend OTP").performClick()
//
//        // We should be back to the phone number input screen
//        composeTestRule.onNodeWithText("Phone Number").assertIsDisplayed()
//        composeTestRule.onNodeWithText("Send OTP").assertIsDisplayed()
//    }
//
//    @Test
//    fun testHandleFirebaseNetworkErrors() {
//        // Set up the compose test rule with the LoginScreen
//        composeTestRule.setContent {
//            INLSTheme {
//                LoginScreen(
//                    navController = mockNavController,
//                    viewModel = mockViewModel
//                )
//            }
//        }
//
//        // Enter email and password
//        composeTestRule.onNodeWithText("Email").performTextInput("test@example.com")
//        composeTestRule.onNodeWithText("Password").performTextInput("password")
//
//        // Click login button
//        composeTestRule.onNodeWithText("Login").performClick()
//
//        // Simulate network error
//        loginStateFlow.value = LoginState.Error("A network error has occurred")
//        composeTestRule.waitForIdle()
//
//        // Error message should be displayed
//        composeTestRule.onNodeWithText("A network error has occurred").assertIsDisplayed()
//    }
//
//    @Test
//    fun testHandleIncorrectEmailPassword() {
//        // Set up the compose test rule with the LoginScreen
//        composeTestRule.setContent {
//            INLSTheme {
//                LoginScreen(
//                    navController = mockNavController,
//                    viewModel = mockViewModel
//                )
//            }
//        }
//
//        // Enter email and password
//        composeTestRule.onNodeWithText("Email").performTextInput("test@example.com")
//        composeTestRule.onNodeWithText("Password").performTextInput("wrong-password")
//
//        // Click login button
//        composeTestRule.onNodeWithText("Login").performClick()
//
//        // Simulate incorrect credentials error
//        loginStateFlow.value = LoginState.Error("Invalid credentials. Please check your email and password.")
//        composeTestRule.waitForIdle()
//
//        // Error message should be displayed
//        composeTestRule.onNodeWithText("Invalid credentials. Please check your email and password.").assertIsDisplayed()
//    }
//}
