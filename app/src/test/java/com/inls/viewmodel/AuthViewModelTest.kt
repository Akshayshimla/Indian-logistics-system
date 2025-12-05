//package com.inls.viewmodel
//
//import com.inls.data.model.User
//import com.inls.data.model.UserRole
//import com.inls.data.repository.AuthRepository
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.ExperimentalCoroutinesApi
//import kotlinx.coroutines.flow.MutableStateFlow
//import kotlinx.coroutines.flow.StateFlow
//import kotlinx.coroutines.flow.first
//import kotlinx.coroutines.flow.flowOf
//import kotlinx.coroutines.test.StandardTestDispatcher
//import kotlinx.coroutines.test.resetMain
//import kotlinx.coroutines.test.runTest
//import kotlinx.coroutines.test.setMain
//import org.junit.After
//import org.junit.Assert.assertEquals
//import org.junit.Assert.assertTrue
//import org.junit.Before
//import org.junit.Test
//import org.mockito.kotlin.any
//import org.mockito.kotlin.doReturn
//import org.mockito.kotlin.eq
//import org.mockito.kotlin.mock
//import org.mockito.kotlin.verify
//import org.mockito.kotlin.whenever
//
//// Import the state classes from the actual implementation
//import com.inls.viewmodel.AuthViewModel.PhoneAuthState
//import com.inls.viewmodel.AuthViewModel.OtpVerificationState
//import com.inls.viewmodel.AuthViewModel.LoginState
//import com.inls.viewmodel.AuthViewModel.ResetPasswordState
//
//@ExperimentalCoroutinesApi
//class AuthViewModelTest {
//
//    private val testDispatcher = StandardTestDispatcher()
//    private lateinit var authRepository: AuthRepository
//    private lateinit var viewModel: AuthViewModel
//    private val testUser = User(
//        id = "test-user-id",
//        email = "test@example.com",
//        name = "Test User",
//        phone = "+1234567890",
//        role = UserRole.CUSTOMER
//    )
//
//    @Before
//    fun setup() {
//        Dispatchers.setMain(testDispatcher)
//
//        // Mock the repository
//        authRepository = mock {
//            on { getCurrentUser() } doReturn MutableStateFlow(null)
//        }
//
//        viewModel = AuthViewModel(authRepository)
//    }
//
//    @After
//    fun tearDown() {
//        Dispatchers.resetMain()
//    }
//
//    @Test
//    fun `test toggle between phone and email login`() = runTest {
//        // Verify the ViewModel has the necessary methods for both login types
//        assertTrue("ViewModel should have login method", ::viewModel.login is Function2<*, *, *>)
//        assertTrue("ViewModel should have startPhoneNumberVerification method",
//            ::viewModel.startPhoneNumberVerification is Function1<*, *>)
//    }
//
//    @Test
//    fun `test login with valid credentials should return success`() = runTest {
//        // Arrange
//        whenever(authRepository.login(any(), any())).thenReturn(Result.success(testUser))
//
//        // Act
//        viewModel.login("test@example.com", "password")
//        testDispatcher.scheduler.advanceUntilIdle()
//
//        // Assert
//        val loginState = viewModel.loginState.value
//        assertTrue(loginState is LoginState.Success)
//        assertEquals(testUser, (loginState as LoginState.Success).user)
//
//        // Verify repository was called
//        verify(authRepository).login("test@example.com", "password")
//    }
//
//    @Test
//    fun `test login with invalid credentials should return error`() = runTest {
//        // Arrange
//        val errorMessage = "Invalid credentials"
//        whenever(authRepository.login(any(), any())).thenReturn(Result.failure(Exception(errorMessage)))
//
//        // Act
//        viewModel.login("wrong@example.com", "wrong-password")
//        testDispatcher.scheduler.advanceUntilIdle()
//
//        // Assert
//        val loginState = viewModel.loginState.value
//        assertTrue(loginState is LoginState.Error)
//        assertEquals(errorMessage, (loginState as LoginState.Error).message)
//    }
//
//    @Test
//    fun `test phone number verification success`() = runTest {
//        // Arrange
//        val verificationId = "test-verification-id"
//        whenever(authRepository.startPhoneNumberVerification(any())).thenReturn(Result.success(verificationId))
//
//        // Act
//        viewModel.startPhoneNumberVerification("+1234567890")
//        testDispatcher.scheduler.advanceUntilIdle()
//
//        // Assert
//        val phoneAuthState = viewModel.phoneAuthState.value
//        assertTrue(phoneAuthState is PhoneAuthState.CodeSent)
//
//        // Verify repository was called
//        verify(authRepository).startPhoneNumberVerification("+1234567890")
//    }
//
//    @Test
//    fun `test phone number verification failure`() = runTest {
//        // Arrange
//        val errorMessage = "Invalid phone number"
//        whenever(authRepository.startPhoneNumberVerification(any())).thenReturn(Result.failure(Exception(errorMessage)))
//
//        // Act
//        viewModel.startPhoneNumberVerification("invalid-number")
//        testDispatcher.scheduler.advanceUntilIdle()
//
//        // Assert
//        val phoneAuthState = viewModel.phoneAuthState.value
//        assertTrue(phoneAuthState is PhoneAuthState.Error)
//        assertEquals(errorMessage, (phoneAuthState as PhoneAuthState.Error).message)
//    }
//
//    @Test
//    fun `test OTP verification success`() = runTest {
//        // Arrange
//        // Set up the verification ID through the viewModel's internal state
//        val verificationId = "test-verification-id"
//        whenever(authRepository.verifyPhoneNumberWithCode(any(), any())).thenReturn(Result.success(testUser))
//
//        // Act - call startPhoneNumberVerification first to set the verification ID
//        viewModel.startPhoneNumberVerification("+1234567890")
//
//        // Now call verifyPhoneNumberWithCode
//        viewModel.verifyPhoneNumberWithCode("123456")
//        testDispatcher.scheduler.advanceUntilIdle()
//
//        // Assert
//        val otpVerificationState = viewModel.otpVerificationState.value
//        assertTrue(otpVerificationState is OtpVerificationState.Success)
//        assertEquals(testUser, (otpVerificationState as OtpVerificationState.Success).user)
//
//        // Verify repository was called with the correct code
//        verify(authRepository).verifyPhoneNumberWithCode(any(), eq("123456"))
//    }
//
//    @Test
//    fun `test OTP verification failure`() = runTest {
//        // Arrange
//        val errorMessage = "Invalid OTP"
//        whenever(authRepository.verifyPhoneNumberWithCode(any(), any()))
//            .thenReturn(Result.failure(Exception(errorMessage)))
//
//        // Call startPhoneNumberVerification to set up the verification ID
//        viewModel.startPhoneNumberVerification("+1234567890")
//
//        // Act
//        viewModel.verifyPhoneNumberWithCode("wrong-otp")
//        testDispatcher.scheduler.advanceUntilIdle()
//
//        // Assert
//        val otpVerificationState = viewModel.otpVerificationState.value
//        assertTrue(otpVerificationState is OtpVerificationState.Error)
//        assertEquals(errorMessage, (otpVerificationState as OtpVerificationState.Error).message)
//    }
//
//    @Test
//    fun `test biometric authentication success`() = runTest {
//        // Arrange
//        whenever(authRepository.authenticateWithBiometrics()).thenReturn(Result.success(testUser))
//
//        // Act
//        viewModel.authenticateWithBiometrics()
//        testDispatcher.scheduler.advanceUntilIdle()
//
//        // Assert
//        val loginState = viewModel.loginState.value
//        assertTrue(loginState is LoginState.Success)
//        assertEquals(testUser, (loginState as LoginState.Success).user)
//
//        // Verify repository was called
//        verify(authRepository).authenticateWithBiometrics()
//    }
//
//    @Test
//    fun `test biometric authentication failure`() = runTest {
//        // Arrange
//        val errorMessage = "Biometric authentication failed"
//        whenever(authRepository.authenticateWithBiometrics()).thenReturn(Result.failure(Exception(errorMessage)))
//
//        // Act
//        viewModel.authenticateWithBiometrics()
//        testDispatcher.scheduler.advanceUntilIdle()
//
//        // Assert
//        val loginState = viewModel.loginState.value
//        assertTrue(loginState is LoginState.Error)
//        assertEquals(errorMessage, (loginState as LoginState.Error).message)
//    }
//
//    @Test
//    fun `test reset login state`() = runTest {
//        // Arrange - Set login state to Success
//        whenever(authRepository.login(any(), any())).thenReturn(Result.success(testUser))
//        viewModel.login("test@example.com", "password")
//        testDispatcher.scheduler.advanceUntilIdle()
//
//        // Verify state is Success
//        assertTrue(viewModel.loginState.value is LoginState.Success)
//
//        // Act - Reset state
//        viewModel.resetLoginState()
//
//        // Assert
//        assertTrue(viewModel.loginState.value is LoginState.Idle)
//    }
//
//    @Test
//    fun `test reset phone auth state`() = runTest {
//        // Arrange - Set phone auth state to CodeSent
//        whenever(authRepository.startPhoneNumberVerification(any())).thenReturn(Result.success("test-id"))
//        viewModel.startPhoneNumberVerification("+1234567890")
//        testDispatcher.scheduler.advanceUntilIdle()
//
//        // Verify state is CodeSent
//        assertTrue(viewModel.phoneAuthState.value is PhoneAuthState.CodeSent)
//
//        // Act - Reset state
//        viewModel.resetPhoneAuthState()
//
//        // Assert
//        assertTrue(viewModel.phoneAuthState.value is PhoneAuthState.Idle)
//    }
//
//    @Test
//    fun `test reset OTP verification state`() = runTest {
//        // Arrange - Set OTP verification state to Error
//        val field = AuthViewModel::class.java.getDeclaredField("verificationId")
//        field.isAccessible = true
//        field.set(viewModel, "test-verification-id")
//
//        whenever(authRepository.verifyPhoneNumberWithCode(any(), any())).thenReturn(Result.failure(Exception("Error")))
//        viewModel.verifyPhoneNumberWithCode("123456")
//        testDispatcher.scheduler.advanceUntilIdle()
//
//        // Verify state is Error
//        assertTrue(viewModel.otpVerificationState.value is OtpVerificationState.Error)
//
//        // Act - Reset state
//        viewModel.resetOtpVerificationState()
//
//        // Assert
//        assertTrue(viewModel.otpVerificationState.value is OtpVerificationState.Idle)
//    }
//
//    @Test
//    fun `test update biometric setting`() = runTest {
//        // Arrange
//        val enabled = true
//
//        // Act
//        viewModel.updateBiometricSetting(enabled)
//        testDispatcher.scheduler.advanceUntilIdle()
//
//        // Verify repository was called with the correct parameter
//        verify(authRepository).updateBiometricSetting(enabled)
//    }
//
//    @Test
//    fun `test reset password state`() = runTest {
//        // Arrange - Set reset password state to Success
//        viewModel.sendPasswordResetEmail("test@example.com")
//        testDispatcher.scheduler.advanceUntilIdle()
//
//        // Verify state is not Idle
//        assertTrue(viewModel.resetPasswordState.value !is ResetPasswordState.Idle)
//
//        // Act - Reset state
//        viewModel.resetPasswordResetState()
//
//        // Assert
//        assertTrue(viewModel.resetPasswordState.value is ResetPasswordState.Idle)
//    }
//}
