package com.buildkt.pricetrack.feature.authenticationcreate

import com.buildkt.pricetrack.domain.AppError

sealed interface CreateAccountIntent {

    data object CreateAccount : CreateAccountIntent

    sealed interface CreateAccountResult : CreateAccountIntent {

        data object Success : CreateAccountResult

        data class Failure(val error: AppError) : CreateAccountResult
    }

    data class EmailChanged(val email: String) : CreateAccountIntent

    data class EmailValidationError(val error: EmailValidationErrorType) : CreateAccountIntent

    data object NavigateBack : CreateAccountIntent

    data object NavigateToLogin : CreateAccountIntent

    data class PasswordChanged(val password: String) : CreateAccountIntent

    data class PasswordValidationError(val error: PasswordValidationErrorType?) : CreateAccountIntent

    /** Emails the confirmation link again. */
    data object ResendVerification : CreateAccountIntent

    sealed interface ResendVerificationResult : CreateAccountIntent {

        data object Success : ResendVerificationResult

        data class Failure(val error: AppError) : ResendVerificationResult
    }

    data object TogglePasswordVisibility : CreateAccountIntent
}
