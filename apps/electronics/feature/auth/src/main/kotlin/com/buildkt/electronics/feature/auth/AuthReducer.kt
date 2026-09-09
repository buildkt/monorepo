package com.buildkt.electronics.feature.auth

import com.buildkt.mvi.Reducer

val AuthReducer: Reducer<AuthUiState, AuthIntent> = Reducer { state, intent ->
    when (intent) {
        AuthIntent.PaneLaunched -> state

        AuthIntent.BackClicked -> state

        AuthIntent.ToggleMode -> state.copy(
            isLoginMode = !state.isLoginMode,
            name = "",
            nameError = null,
            email = "",
            emailError = null,
            password = "",
            passwordError = null,
            confirmPassword = "",
            confirmPasswordError = null,
            error = null,
        )

        is AuthIntent.NameChanged -> state.copy(
            name = intent.value,
            nameError = null,
            error = null,
        )

        is AuthIntent.NameValidationResult -> state.copy(nameError = intent.error)

        is AuthIntent.EmailChanged -> state.copy(
            email = intent.value,
            emailError = null,
            error = null,
        )

        is AuthIntent.EmailValidationResult -> state.copy(emailError = intent.error)

        is AuthIntent.PasswordChanged -> state.copy(
            password = intent.value,
            passwordError = null,
            error = null,
        )

        is AuthIntent.PasswordValidationResult -> state.copy(passwordError = intent.error)

        is AuthIntent.ConfirmPasswordChanged -> state.copy(
            confirmPassword = intent.value,
            confirmPasswordError = null,
            error = null,
        )

        is AuthIntent.ConfirmPasswordValidationResult -> state.copy(
            confirmPasswordError = intent.error,
        )

        AuthIntent.SubmitClicked -> state.copy(isLoading = true, error = null)

        AuthIntent.AuthResult.Success -> state.copy(
            isLoading = false,
            isAuthenticated = true,
        )

        is AuthIntent.AuthResult.Failure -> state.copy(
            isLoading = false,
            error = intent.message,
        )

        AuthIntent.SkipClicked -> state
    }
}
