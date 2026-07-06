package com.buildkt.supermarket.feature.auth

sealed interface LoginIntent {
    data object BackClicked : LoginIntent

    data class EmailChanged(val email: String) : LoginIntent

    data class PasswordChanged(val password: String) : LoginIntent

    data object TogglePasswordVisibility : LoginIntent
    data object LoginClicked : LoginIntent
    data object ForgotPasswordClicked : LoginIntent
    data object SignUpClicked : LoginIntent
    data object GoogleLoginClicked : LoginIntent
    data object AppleLoginClicked : LoginIntent
    data object ContinueAsGuestClicked : LoginIntent

    sealed interface LoginResult : LoginIntent {
        data object Success : LoginResult

        data class Failure(val message: String) : LoginResult
    }
}
