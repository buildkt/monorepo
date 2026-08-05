package com.buildkt.pricetrack.feature.authentication.login

import com.buildkt.mvi.Reducer

val LoginReducer: Reducer<LoginUiState, LoginIntent> = Reducer { state, intent ->
    when (intent) {
        is LoginIntent.EmailChanged -> state.copy(
            email = intent.email,
            emailError = null,
        )

        is LoginIntent.EmailValidationError -> state.copy(
            emailError = intent.error
        )

        is LoginIntent.Login -> state.copy(
            isLoading = true,
            error = null
        )

        is LoginIntent.LoginResult.Failure -> state.copy(
            isLoading = false,
            error = intent.error.message
        )

        is LoginIntent.LoginResult.Success -> state

        is LoginIntent.NavigateToCreateAccount -> state

        is LoginIntent.PasswordChanged -> state.copy(
            password = intent.password,
            passwordError = null,
        )

        is LoginIntent.PasswordValidationError -> state.copy(
            passwordError = intent.error
        )

        is LoginIntent.TogglePasswordVisibility -> state.copy(
            isPasswordVisible = !state.isPasswordVisible
        )
    }
}
