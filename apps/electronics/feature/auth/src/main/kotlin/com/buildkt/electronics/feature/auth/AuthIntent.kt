package com.buildkt.electronics.feature.auth

import com.buildkt.mvi.TriggersSideEffect

sealed interface AuthIntent {

    data object PaneLaunched : AuthIntent

    @TriggersSideEffect
    data object BackClicked : AuthIntent

    data object ToggleMode : AuthIntent

    @TriggersSideEffect
    data class NameChanged(val value: String) : AuthIntent

    data class NameValidationResult(val error: String?) : AuthIntent

    @TriggersSideEffect
    data class EmailChanged(val value: String) : AuthIntent

    data class EmailValidationResult(val error: String?) : AuthIntent

    @TriggersSideEffect
    data class PasswordChanged(val value: String) : AuthIntent

    data class PasswordValidationResult(val error: String?) : AuthIntent

    @TriggersSideEffect
    data class ConfirmPasswordChanged(val value: String) : AuthIntent

    data class ConfirmPasswordValidationResult(val error: String?) : AuthIntent

    @TriggersSideEffect
    data object SubmitClicked : AuthIntent

    sealed interface AuthResult : AuthIntent {
        @TriggersSideEffect
        data object Success : AuthResult

        data class Failure(val message: String) : AuthResult
    }

    @TriggersSideEffect
    data object SkipClicked : AuthIntent
}
