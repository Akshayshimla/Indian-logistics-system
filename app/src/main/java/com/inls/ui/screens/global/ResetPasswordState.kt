package com.inls.ui.screens.global

/**
 * Represents the state of the password reset process.
 */
sealed class ResetPasswordState {
    /**
     * Initial state, no action taken yet
     */
    object Idle : ResetPasswordState()

    /**
     * Reset password email is being sent
     */
    object Loading : ResetPasswordState()

    /**
     * Reset password email was sent successfully
     * @property message Success message to display
     */
    data class Success(val message: String) : ResetPasswordState()

    /**
     * An error occurred during password reset
     * @property message Error message to display
     */
    data class Error(val message: String) : ResetPasswordState()
}
