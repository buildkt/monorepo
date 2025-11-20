package com.fabrik.feature.signup

import com.fabrik.config.GenerateConfigurationDsl
import com.fabrik.mvi.noOpSideEffect
import com.fabrik.mvi.SideEffect

@GenerateConfigurationDsl
data class SignupConfiguration(
    val route: String,
    val sideEffects: SignupSideEffects,
)

data class SignupSideEffects(
    val onSignupSuccess: SideEffect<SignupUiState, SignUpIntent> = noOpSideEffect(),
    val performSignup: SideEffect<SignupUiState, SignUpIntent> = noOpSideEffect(),
    val validateUsername: SideEffect<SignupUiState, SignUpIntent> = ValidateUsername,
    val validateEmail: SideEffect<SignupUiState, SignUpIntent> = ValidateEmail,
    val validatePassword: SideEffect<SignupUiState, SignUpIntent> = ValidatePassword,
    val loginWithFacebook: SideEffect<SignupUiState, SignUpIntent> = noOpSideEffect(),
    val loginWithGoogle: SideEffect<SignupUiState, SignUpIntent> = noOpSideEffect(),
    val navigateToLogin: SideEffect<SignupUiState, SignUpIntent> = noOpSideEffect(),
)
