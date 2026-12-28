package com.buildkt.pricetrack.feature.authenticationlogin

import com.buildkt.mvi.MviReducer
import com.buildkt.mvi.Reducer

@MviReducer
val LoginReducer: Reducer<LoginUiState, LoginIntent> = Reducer { state, intent ->
    when (intent) {
        is LoginIntent.BiometricLogin -> state.copy(
            isLoading = true,
            error = null,
            isBiometricAvailable = true,
        )

        is LoginIntent.BiometricLoginNoAvailable -> state.copy(
            isLoading = false,
            isBiometricAvailable = false,
        )

        is LoginIntent.CheckBiometricAvailability -> state.copy(
            isLoading = true,
        )

        is LoginIntent.CheckSessionExpired -> state

        is LoginIntent.EmailChanged -> state.copy(
            email = intent.email,
            emailError = null,
            error = null,
            isVerificationResent = false,
        )

        is LoginIntent.EmailValidationError -> state.copy(
            emailError = intent.error
        )

        is LoginIntent.GoogleLogin, is LoginIntent.Login -> state.copy(
            isLoading = true,
            error = null,
            isVerificationResent = false,
        )

        is LoginIntent.LoginResult.Failure -> state.copy(
            isLoading = false,
            error = intent.error
        )

        is LoginIntent.LoginResult.Success -> state

        is LoginIntent.NavigateToCreateAccount -> state

        is LoginIntent.NavigateToForgotPassword -> state

        is LoginIntent.PasswordChanged -> state.copy(
            password = intent.password,
            passwordError = null,
            error = null,
        )

        is LoginIntent.PasswordValidationError -> state.copy(
            passwordError = intent.error
        )

        is LoginIntent.ResendVerification -> state.copy(isLoading = true)

        is LoginIntent.ResendVerificationResult.Failure -> state.copy(
            isLoading = false,
            error = intent.error
        )

        is LoginIntent.ResendVerificationResult.Success -> state.copy(
            isLoading = false,
            error = null,
            isVerificationResent = true,
        )

        is LoginIntent.SessionExpired -> state.copy(isSessionExpired = true)

        is LoginIntent.TogglePasswordVisibility -> state.copy(
            isPasswordVisible = !state.isPasswordVisible
        )
    }
}
