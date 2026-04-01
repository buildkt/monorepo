package com.buildkt.feature.signup

import com.buildkt.mvi.TriggersSideEffect

sealed interface SignUpIntent {

    @TriggersSideEffect
    data class UsernameChanged(val value: String) : SignUpIntent

    @TriggersSideEffect
    data class UsernameValidationError(val error: String?) : SignUpIntent

    @TriggersSideEffect
    data class EmailChanged(val value: String) : SignUpIntent

    @TriggersSideEffect
    data class EmailValidationError(val error: String?) : SignUpIntent

    @TriggersSideEffect
    data class PhoneNumberChanged(val value: String) : SignUpIntent

    @TriggersSideEffect
    data class PhoneNumberValidationError(val error: String?) : SignUpIntent

    @TriggersSideEffect
    data class PasswordChanged(val value: String) : SignUpIntent

    @TriggersSideEffect
    data class PasswordValidationError(val error: String?) : SignUpIntent

    @TriggersSideEffect
    object TogglePasswordVisibility : SignUpIntent

    @TriggersSideEffect
    object SignupClicked : SignUpIntent

    @TriggersSideEffect
    object LoginWithFacebookClicked : SignUpIntent

    @TriggersSideEffect
    object LoginWithGoogleClicked : SignUpIntent

    @TriggersSideEffect
    object NavigateToLogin : SignUpIntent

    @TriggersSideEffect
    object SignupSuccess : SignUpIntent

    @TriggersSideEffect
    data class SignupFailed(val error: String) : SignUpIntent
}
