package com.inls.ui.navigation.login

import androidx.navigation.NavController
import com.inls.data.model.UserRole
import com.inls.ui.navigation.NavRoutes

/**
 * Utility functions for login-related navigation.
 */
object LoginNavigation {
    
    /**
     * Navigates to the appropriate home screen based on the user's role.
     *
     * @param role The user role to determine the destination
     * @param navController The navigation controller to perform the navigation
     */
    /**
     * Returns the route for the given user role.
     *
     * @param role The user role to get the route for
     * @return The route string for the given role
     */
    fun getRouteForRole(role: UserRole): String = when (role) {
        UserRole.CUSTOMER -> NavRoutes.CustomerDashboard.route
        UserRole.DRIVER -> NavRoutes.DriverDashboard.route
        UserRole.UNION_ADMIN -> NavRoutes.UnionAdminDashboard.route
        UserRole.SUPER_ADMIN -> NavRoutes.SuperAdminDashboard.route
    }

    /**
     * Navigates to the appropriate home screen based on the user's role.
     *
     * @param role The user role to determine the destination
     * @param navController The navigation controller to perform the navigation
     */
    fun navigateBasedOnRole(role: UserRole, navController: NavController) {
        // Get the route based on user role
        val route = getRouteForRole(role)
        
        // Navigate to the determined route
        navController.navigate(route) {
            popUpTo(NavRoutes.Login.route) { inclusive = true }
        }
    }
}
