package com.buildkt.pricetrack.feature.authentication.create

sealed interface CreateAccountIntent {

    data object CreateAccount : CreateAccountIntent

    sealed interface CreateAccountResult : CreateAccountIntent {

        data object Success : CreateAccountResult

        data class Failure(val error: Throwable) : CreateAccountResult
    }

    data class EmailChanged(val email: String) : CreateAccountIntent

    data class EmailValidationError(val error: EmailValidationErrorType) : CreateAccountIntent

    data object NavigateBack : CreateAccountIntent

    data object NavigateToLogin : CreateAccountIntent

    data class PasswordChanged(val password: String) : CreateAccountIntent

    data class PasswordValidationError(val error: PasswordValidationErrorType?) : CreateAccountIntent

    data object TogglePasswordVisibility : CreateAccountIntent
}
