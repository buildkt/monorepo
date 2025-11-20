package com.fabrik.feature.signup

sealed interface SignUpIntent {
    data class UsernameChanged(val value: String) : SignUpIntent
    data class UsernameValidationError(val error: String?) : SignUpIntent

    data class EmailChanged(val value: String) : SignUpIntent
    data class EmailValidationError(val error: String?) : SignUpIntent

    data class PhoneNumberChanged(val value: String) : SignUpIntent
    data class PhoneNumberValidationError(val error: String?) : SignUpIntent

    data class PasswordChanged(val value: String) : SignUpIntent
    data class PasswordValidationError(val error: String?) : SignUpIntent

    object TogglePasswordVisibility : SignUpIntent
    object SignupClicked : SignUpIntent
    object LoginWithFacebookClicked : SignUpIntent
    object LoginWithGoogleClicked : SignUpIntent
    object NavigateToLogin : SignUpIntent

    object SignupSuccess : SignUpIntent
    data class SignupFailed(val error: String) : SignUpIntent
}
