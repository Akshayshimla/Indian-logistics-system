//package com.inls.ui.screens.trips
//
//import androidx.compose.ui.test.*
//import androidx.compose.ui.test.junit4.createComposeRule
//import androidx.test.ext.junit.runners.AndroidJUnit4
//import com.inls.data.model.TripStatus
//import com.inls.ui.viewmodels.ActiveTripsViewModel
//import com.inls.ui.viewmodels.ActiveTripsUiState
//import io.mockk.every
//import io.mockk.mockk
//import kotlinx.coroutines.flow.MutableStateFlow
//import org.junit.Rule
//import org.junit.Test
//import org.junit.runner.RunWith
//
//@RunWith(AndroidJUnit4::class)
//class ActiveTripsScreenTest {
//
//    @get:Rule
//    val composeTestRule = createComposeRule()
//
//    private val mockViewModel = mockk<ActiveTripsViewModel>(relaxed = true)
//    private val uiState = MutableStateFlow(ActiveTripsUiState())
//
//    @Test
//    fun testLoadingState() {
//        // Setup
//        every { mockViewModel.uiState } returns uiState
//        uiState.value = ActiveTripsUiState(isLoading = true)
//
//        // Launch the UI
//        composeTestRule.setContent {
//            ActiveTripsScreen(
//                viewModel = mockViewModel,
//                navigateToTripDetails = {},
//                navigateBack = {}
//            )
//        }
//
//        // Verify loading skeleton is displayed
//        composeTestRule.onNodeWithTag("loading_skeleton").assertExists()
//    }
//
//    @Test
//    fun testFilterBadgeVisibility() {
//        // Setup
//        every { mockViewModel.uiState } returns uiState
//        uiState.value = ActiveTripsUiState(isLoading = false)
//
//        // Launch the UI
//        composeTestRule.setContent {
//            ActiveTripsScreen(
//                viewModel = mockViewModel,
//                navigateToTripDetails = {},
//                navigateBack = {}
//            )
//        }
//
//        // Search for something to trigger filter badge
//        composeTestRule.onNodeWithTag("search_field").performTextInput("test")
//
//        // Verify filter badge is shown
//        composeTestRule.onNodeWithTag("filter_badge").assertExists()
//
//        // Clear search
//        composeTestRule.onNodeWithTag("search_field").performTextClearance()
//
//        // Verify filter badge is hidden
//        composeTestRule.onNodeWithTag("filter_badge").assertDoesNotExist()
//    }
//
//    @Test
//    fun testFilterChips() {
//        // Setup
//        every { mockViewModel.uiState } returns uiState
//        uiState.value = ActiveTripsUiState(isLoading = false)
//
//        // Launch the UI
//        composeTestRule.setContent {
//            ActiveTripsScreen(
//                viewModel = mockViewModel,
//                navigateToTripDetails = {},
//                navigateBack = {}
//            )
//        }
//
//        // Open filter
//        composeTestRule.onNodeWithContentDescription("Filter").performClick()
//
//        // Verify filter chips are displayed
//        composeTestRule.onNodeWithText(TripStatus.PENDING.toDisplayString()).assertExists()
//        composeTestRule.onNodeWithText(TripStatus.IN_PROGRESS.toDisplayString()).assertExists()
//
//        // Select a filter
//        composeTestRule.onNodeWithText(TripStatus.PENDING.toDisplayString()).performClick()
//
//        // Verify active filters summary is shown
//        composeTestRule.onNodeWithTag("active_filters_summary").assertExists()
//
//        // Clear filters
//        composeTestRule.onNodeWithText("Clear all").performClick()
//
//        // Verify active filters summary is hidden
//        composeTestRule.onNodeWithTag("active_filters_summary").assertDoesNotExist()
//    }
//}
