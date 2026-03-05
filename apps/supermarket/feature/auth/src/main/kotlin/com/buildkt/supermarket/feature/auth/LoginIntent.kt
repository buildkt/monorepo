package com.buildkt.supermarket.feature.auth

import com.buildkt.mvi.TriggersSideEffect

sealed interface LoginIntent {

    @TriggersSideEffect
    data object BackClicked : LoginIntent

    data class EmailChanged(val email: String) : LoginIntent

    data class PasswordChanged(val password: String) : LoginIntent

    data object TogglePasswordVisibility : LoginIntent

    @TriggersSideEffect
    data object LoginClicked : LoginIntent

    @TriggersSideEffect
    data object ForgotPasswordClicked : LoginIntent

    @TriggersSideEffect
    data object SignUpClicked : LoginIntent

    @TriggersSideEffect
    data object GoogleLoginClicked : LoginIntent

    @TriggersSideEffect
    data object AppleLoginClicked : LoginIntent

    @TriggersSideEffect
    data object ContinueAsGuestClicked : LoginIntent

    sealed interface LoginResult : LoginIntent {
        @TriggersSideEffect
        data object Success : LoginResult

        data class Failure(val message: String) : LoginResult
    }
}
