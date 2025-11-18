package com.fabrik.feature.signup

import com.fabrik.config.GenerateConfigurationDsl
import com.fabrik.mvi.NoOpSideEffect
import com.fabrik.mvi.SideEffect

@GenerateConfigurationDsl
data class SignupConfiguration(
    val route: String,
    val sideEffects: SignupSideEffects,
)

data class SignupSideEffects(
    val onSignupSuccess: SideEffect<SignupUiState, SignUpIntent> = NoOpSideEffect(),
    val performSignup: SideEffect<SignupUiState, SignUpIntent> = NoOpSideEffect(),
    val validateUsername: SideEffect<SignupUiState, SignUpIntent> = ValidateUsername,
    val validateEmail: SideEffect<SignupUiState, SignUpIntent> = ValidateEmail,
    val validatePassword: SideEffect<SignupUiState, SignUpIntent> = ValidatePassword,
    val loginWithFacebook: SideEffect<SignupUiState, SignUpIntent> = NoOpSideEffect(),
    val loginWithGoogle: SideEffect<SignupUiState, SignUpIntent> = NoOpSideEffect(),
    val navigateToLogin: SideEffect<SignupUiState, SignUpIntent> = NoOpSideEffect(),
)
