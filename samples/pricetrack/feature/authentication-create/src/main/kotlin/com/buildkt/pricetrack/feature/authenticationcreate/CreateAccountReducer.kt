package com.buildkt.pricetrack.feature.authenticationcreate

import com.buildkt.mvi.MviReducer
import com.buildkt.mvi.Reducer

@MviReducer
val CreateAccountReducer: Reducer<CreateAccountUiState, CreateAccountIntent> = Reducer { state, intent ->
    when (intent) {
        is CreateAccountIntent.EmailChanged -> state.copy(
            email = intent.email,
            emailError = null,
            error = null,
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
            error = intent.error
        )

        is CreateAccountIntent.CreateAccountResult.Success -> state.copy(isLoading = false)

        is CreateAccountIntent.NavigateBack -> state.copy(isLoading = true)

        is CreateAccountIntent.NavigateToLogin -> state

        is CreateAccountIntent.PasswordChanged -> state.copy(
            password = intent.password,
            passwordError = null,
            error = null,
        )

        is CreateAccountIntent.PasswordValidationError -> state.copy(
            passwordError = intent.error
        )

        is CreateAccountIntent.TogglePasswordVisibility -> state.copy(
            isPasswordVisible = !state.isPasswordVisible
        )
    }
}
