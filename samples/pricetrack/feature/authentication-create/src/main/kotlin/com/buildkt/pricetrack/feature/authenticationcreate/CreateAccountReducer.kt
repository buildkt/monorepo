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

        is CreateAccountIntent.CreateAccountResult.Success -> state.copy(
            isLoading = false,
            isAwaitingVerification = true,
            password = "", // Not needed any more
        )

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

        is CreateAccountIntent.ResendVerification -> state.copy(
            isLoading = true,
            isVerificationResent = false,
            error = null,
        )

        is CreateAccountIntent.ResendVerificationResult.Failure -> state.copy(
            isLoading = false,
            error = intent.error,
        )

        is CreateAccountIntent.ResendVerificationResult.Success -> state.copy(
            isLoading = false,
            isVerificationResent = true,
        )

        is CreateAccountIntent.TogglePasswordVisibility -> state.copy(
            isPasswordVisible = !state.isPasswordVisible
        )
    }
}
