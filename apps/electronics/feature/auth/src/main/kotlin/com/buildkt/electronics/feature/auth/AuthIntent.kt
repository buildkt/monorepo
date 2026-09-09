package com.buildkt.electronics.feature.auth

sealed interface AuthIntent {

    data object PaneLaunched : AuthIntent
    data object BackClicked : AuthIntent

    data object ToggleMode : AuthIntent
    data class NameChanged(val value: String) : AuthIntent

    data class NameValidationResult(val error: String?) : AuthIntent
    data class EmailChanged(val value: String) : AuthIntent

    data class EmailValidationResult(val error: String?) : AuthIntent
    data class PasswordChanged(val value: String) : AuthIntent

    data class PasswordValidationResult(val error: String?) : AuthIntent
    data class ConfirmPasswordChanged(val value: String) : AuthIntent

    data class ConfirmPasswordValidationResult(val error: String?) : AuthIntent
    data object SubmitClicked : AuthIntent

    sealed interface AuthResult : AuthIntent {
        data object Success : AuthResult

        data class Failure(val message: String) : AuthResult
    }
    data object SkipClicked : AuthIntent
}
