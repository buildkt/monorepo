package com.buildkt.pricetrack.feature.authenticationpasswordreset

import com.buildkt.pricetrack.domain.AppError

sealed interface ResetPasswordIntent {

    data object NavigateToForgotPassword : ResetPasswordIntent

    data object NavigateToLogin : ResetPasswordIntent

    data class PasswordChanged(val password: String) : ResetPasswordIntent

    /** Saves the new password; [token] comes from the emailed link. */
    data class SavePassword(val token: String) : ResetPasswordIntent

    sealed interface SavePasswordResult : ResetPasswordIntent {

        data object Success : SavePasswordResult

        data class Failure(val error: AppError) : SavePasswordResult
    }

    data object TogglePasswordVisibility : ResetPasswordIntent
}
