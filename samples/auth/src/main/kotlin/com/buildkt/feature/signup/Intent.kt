package com.buildkt.feature.signup

import com.buildkt.mvi.WithSideEffect

sealed interface SignUpIntent {
    @WithSideEffect
    data class UsernameChanged(val value: String) : SignUpIntent
    @WithSideEffect
    data class UsernameValidationError(val error: String?) : SignUpIntent
    @WithSideEffect
    data class EmailChanged(val value: String) : SignUpIntent
    @WithSideEffect
    data class EmailValidationError(val error: String?) : SignUpIntent
    @WithSideEffect
    data class PhoneNumberChanged(val value: String) : SignUpIntent
    @WithSideEffect
    data class PhoneNumberValidationError(val error: String?) : SignUpIntent
    @WithSideEffect
    data class PasswordChanged(val value: String) : SignUpIntent
    @WithSideEffect
    data class PasswordValidationError(val error: String?) : SignUpIntent
    @WithSideEffect
    object TogglePasswordVisibility : SignUpIntent
    @WithSideEffect
    object SignupClicked : SignUpIntent
    @WithSideEffect
    object LoginWithFacebookClicked : SignUpIntent
    @WithSideEffect
    object LoginWithGoogleClicked : SignUpIntent
    @WithSideEffect
    object NavigateToLogin : SignUpIntent
    @WithSideEffect
    object SignupSuccess : SignUpIntent
    @WithSideEffect
    data class SignupFailed(val error: String) : SignUpIntent
}
