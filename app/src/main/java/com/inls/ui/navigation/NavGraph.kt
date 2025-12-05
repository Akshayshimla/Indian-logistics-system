package com.inls.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavHost
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.inls.ui.screens.global.SplashScreen
import com.inls.ui.screens.global.OnboardingScreen
import com.inls.ui.screens.global.LanguageSelectionScreen
import com.inls.ui.screens.global.BiometricSetupScreen
import com.inls.ui.screens.global.ResetPasswordScreen
import com.inls.ui.screens.global.LoginScreen
import com.inls.ui.screens.superadmin.SuperAdminDashboardScreen
import com.inls.ui.screens.superadmin.ManageUnionsScreen
import com.inls.ui.screens.superadmin.CreateUnionScreen
import com.inls.ui.screens.superadmin.DisputeCenterScreen
import com.inls.ui.screens.superadmin.PlatformAnalyticsScreen
import com.inls.ui.screens.superadmin.RbacManagementScreen
import com.inls.ui.screens.superadmin.SuperAdminSettingsScreen
import com.inls.ui.screens.trips.ActiveTripsScreen
import com.inls.ui.screens.driver.DriverHomeScreen
import com.inls.ui.screens.driver.DriverProfileScreen
import com.inls.ui.screens.driver.DriverKycUploadScreen
import com.inls.ui.screens.driver.DriverSettingsScreen
import com.inls.ui.screens.driver.DriverSupportScreen
import com.inls.ui.screens.driver.DriverNotificationsScreen
import com.inls.ui.screens.driver.AssignedTripsScreen
import com.inls.ui.screens.driver.TripDetailsScreen
import com.inls.ui.screens.driver.MarkTripCompleteScreen
import com.inls.ui.screens.driver.TripTrackingMapScreen
import com.inls.ui.screens.driver.EarningsScreen
import com.inls.ui.viewmodels.AuthViewModel
import androidx.hilt.navigation.compose.hiltViewModel
import com.inls.ui.screens.superadmin.UnionDetailsScreen

/**
 * Navigation routes for the app
 */
sealed class NavRoutes(val route: String) {
    // Global routes
    data object Splash : NavRoutes("splash")
    data object LanguageSelection : NavRoutes("language_selection")
    data object Onboarding : NavRoutes("onboarding")

    data object Login : NavRoutes("login")
    data object BiometricSetup : NavRoutes("biometric_setup")
    data object ResetPassword : NavRoutes("reset_password")
    
    // Customer routes
    data object CustomerDashboard : NavRoutes("customer_dashboard")
    
    // Driver routes
    data object DriverDashboard : NavRoutes("driver_dashboard")
    data object DriverProfile : NavRoutes("driver_profile")
    data object DriverKycUpload : NavRoutes("driver_kyc_upload")
    data object DriverSettings : NavRoutes("driver_settings")
    data object DriverSupport : NavRoutes("driver_support")
    data object DriverNotifications : NavRoutes("driver_notifications")
    data object AssignedTrips : NavRoutes("assigned_trips")
    data object TripDetails : NavRoutes("trip_details/{tripId}")
    data object MarkTripComplete : NavRoutes("mark_trip_complete/{tripId}")
    data object TripTrackingMap : NavRoutes("trip_tracking_map/{tripId}")
    data object DriverEarnings : NavRoutes("driver_earnings")
    
    // Admin routes
    data object UnionAdminDashboard : NavRoutes("union_admin_dashboard")
    
    // Super Admin routes
    data object SuperAdminDashboard : NavRoutes("super_admin_dashboard")
    data object ManageUnions : NavRoutes("manage_unions")
    data object CreateUnion : NavRoutes("create_union")
    data object DisputeCenter : NavRoutes("dispute_center")
    data object PlatformAnalytics : NavRoutes("platform_analytics")
    data object RbacManagement : NavRoutes("rbac_management")
    data object SuperAdminSettings : NavRoutes("super_admin_settings")
    data object ActiveTrips : NavRoutes("active_trips")
    data object UnionDetails : NavRoutes("union_details/{unionId}")
    
    // Helper methods for parameterized routes
    fun createRoute(vararg params: String): String {
        var route = this.route
        params.forEach { param ->
            route = route.replaceFirst("{}", param)
        }
        return route
    }
    
    // Helper methods for specific parameterized routes
    fun TripDetails.createRoute(tripId: String): String {
        return "trip_details/$tripId"
    }
    
    fun MarkTripComplete.createRoute(tripId: String): String {
        return "mark_trip_complete/$tripId"
    }
    
    fun TripTrackingMap.createRoute(tripId: String): String {
        return "trip_tracking_map/$tripId"
    }
    
    fun UnionDetails.createRoute(unionId: String): String {
        return "union_details/$unionId"
    }
}

/**
 * Main navigation graph for the app with auto-created NavController
 */
@Composable
fun NavGraph(startDestination: String = NavRoutes.Splash.route) {
    val navController = rememberNavController()
    NavGraph(navController = navController, startDestination = startDestination)
}

/**
 * Main navigation graph for the app with provided NavController
 */
@Composable
fun NavGraph(navController: NavHostController, startDestination: String = NavRoutes.Splash.route) {
    // Create a shared AuthViewModel instance that will be used by both LoginScreen and BiometricSetupScreen
    val sharedAuthViewModel: AuthViewModel = hiltViewModel()
    
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Global screens
        composable(NavRoutes.Splash.route) {
            SplashScreen(navController = navController)
        }
        
        composable(NavRoutes.Login.route) {
            // Use the shared AuthViewModel instance
            LoginScreen(navController = navController, authViewModel = sharedAuthViewModel)
        }
        
        composable(NavRoutes.Onboarding.route) {
            OnboardingScreen(navController = navController)
        }
        
        composable(NavRoutes.LanguageSelection.route) {
            LanguageSelectionScreen(navController = navController)
        }
        
        composable(NavRoutes.BiometricSetup.route) {
            // Use the shared AuthViewModel instance
            BiometricSetupScreen(navController = navController, viewModel = sharedAuthViewModel)
        }
        
        composable(NavRoutes.ResetPassword.route) {
            ResetPasswordScreen(navController = navController)
        }
        
        // Customer screens
        composable(NavRoutes.CustomerDashboard.route) {
            // TODO: Replace with actual CustomerDashboardScreen when implemented
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Customer Dashboard")
            }
        }
        
        // Driver screens
        composable(NavRoutes.DriverDashboard.route) {
            DriverHomeScreen(navController = navController)
        }
        
        composable(NavRoutes.DriverProfile.route) {
            DriverProfileScreen(navController = navController)
        }
        
        composable(NavRoutes.DriverKycUpload.route) {
            DriverKycUploadScreen(navController = navController)
        }
        
        composable(NavRoutes.DriverSettings.route) {
            DriverSettingsScreen(navController = navController)
        }
        
        composable(NavRoutes.DriverSupport.route) {
            DriverSupportScreen(navController = navController)
        }
        
        composable(NavRoutes.DriverNotifications.route) {
            DriverNotificationsScreen(navController = navController)
        }
        
        composable(NavRoutes.AssignedTrips.route) {
            AssignedTripsScreen(navController = navController)
        }
        
        composable(NavRoutes.TripDetails.route) { backStackEntry ->
            val tripId = backStackEntry.arguments?.getString("tripId") ?: ""
            TripDetailsScreen(
                navController = navController,
                tripId = tripId
            )
        }
        
        composable(NavRoutes.MarkTripComplete.route) { backStackEntry ->
            val tripId = backStackEntry.arguments?.getString("tripId") ?: ""
            MarkTripCompleteScreen(
                navController = navController,
                tripId = tripId
            )
        }
        
        composable(NavRoutes.TripTrackingMap.route) { backStackEntry ->
            val tripId = backStackEntry.arguments?.getString("tripId") ?: ""
            TripTrackingMapScreen(
                navController = navController,
                tripId = tripId
            )
        }
        
        composable(NavRoutes.DriverEarnings.route) {
            EarningsScreen(navController = navController)
        }
        
        // Admin screens will be added here
        
        // Super Admin screens
        composable(NavRoutes.SuperAdminDashboard.route) {
            SuperAdminDashboardScreen(navController = navController)
        }
        
        composable(NavRoutes.ManageUnions.route) {
            ManageUnionsScreen(navController = navController)
        }
        
        composable(NavRoutes.CreateUnion.route) {
            CreateUnionScreen(navController = navController)
        }
        
        composable(NavRoutes.DisputeCenter.route) {
            DisputeCenterScreen(navController = navController)
        }
        
        composable(NavRoutes.PlatformAnalytics.route) {
            PlatformAnalyticsScreen(navController = navController)
        }
        
        composable(NavRoutes.RbacManagement.route) {
            RbacManagementScreen(navController = navController)
        }
        
        composable(NavRoutes.SuperAdminSettings.route) {
            SuperAdminSettingsScreen(navController = navController)
        }
        
        // Active Trips screen
        composable(NavRoutes.ActiveTrips.route) {
            ActiveTripsScreen(
                onBackClick = { navController.popBackStack() },
                onTripClick = { tripId ->
                    // Navigate to trip details
                    navController.navigate(NavRoutes.TripDetails.route.replace("{tripId}", tripId))
                }
            )
        }
        
        composable(NavRoutes.UnionDetails.route) { backStackEntry ->
            val unionId = backStackEntry.arguments?.getString("unionId") ?: ""
            UnionDetailsScreen(
                navController = navController,
                unionId = unionId
            )
        }
    }
}