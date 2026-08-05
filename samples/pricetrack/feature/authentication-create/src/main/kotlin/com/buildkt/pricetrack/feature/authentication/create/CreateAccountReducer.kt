package com.buildkt.pricetrack.feature.authentication.create

import com.buildkt.mvi.Reducer

val CreateAccountReducer: Reducer<CreateAccountUiState, CreateAccountIntent> = Reducer { state, intent ->
    when (intent) {
        is CreateAccountIntent.EmailChanged -> state.copy(
            email = intent.email,
            emailError = null,
        )

        is CreateAccountIntent.EmailValidationError -> state.copy(
            emailError = intent.error
        )

        is CreateAccountIntent.CreateAccount -> state.copy(
            isLoading = true,
            error = null
        )

        is CreateAccountIntent.CreateAccountResult.Failure -> state.copy(
            isLoading = false,
            error = intent.error.message
        )

        is CreateAccountIntent.CreateAccountResult.Success -> state.copy(isLoading = false)

        is CreateAccountIntent.NavigateBack -> state.copy(isLoading = true)

        is CreateAccountIntent.NavigateToLogin -> state.copy(isLoading = true)

        is CreateAccountIntent.PasswordChanged -> state.copy(
            password = intent.password,
            passwordError = null,
        )

        is CreateAccountIntent.PasswordValidationError -> state.copy(
            passwordError = intent.error
        )

        is CreateAccountIntent.TogglePasswordVisibility -> state.copy(
            isPasswordVisible = !state.isPasswordVisible
        )
    }
}
