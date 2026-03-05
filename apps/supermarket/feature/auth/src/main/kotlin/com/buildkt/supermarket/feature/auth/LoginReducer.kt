package com.buildkt.supermarket.feature.auth

import com.buildkt.mvi.Reducer

val LoginReducer: Reducer<LoginUiState, LoginIntent> = Reducer { state, intent ->
    when (intent) {
        LoginIntent.BackClicked -> state

        is LoginIntent.EmailChanged -> state.copy(
            email = intent.email,
            emailError = validateEmail(intent.email),
            error = null,
        )

        is LoginIntent.PasswordChanged -> state.copy(
            password = intent.password,
            passwordError = validatePassword(intent.password),
            error = null,
        )

        LoginIntent.TogglePasswordVisibility -> state.copy(
            passwordVisible = !state.passwordVisible,
        )

        LoginIntent.LoginClicked -> state.copy(isLoading = true, error = null)

        LoginIntent.ForgotPasswordClicked,
        LoginIntent.SignUpClicked,
        LoginIntent.GoogleLoginClicked,
        LoginIntent.AppleLoginClicked,
        LoginIntent.ContinueAsGuestClicked -> state

        LoginIntent.LoginResult.Success -> state.copy(isLoading = false)

        is LoginIntent.LoginResult.Failure -> state.copy(
            isLoading = false,
            error = intent.message,
        )
    }
}

private fun validateEmail(email: String): String? {
    return when {
        email.isBlank() -> null
        !email.contains("@") -> "Invalid email format"
        else -> null
    }
}

private fun validatePassword(password: String): String? {
    return when {
        password.isBlank() -> null
        password.length < 8 -> "Password must be at least 8 characters"
        else -> null
    }
}
