package com.fabrik.feature.signup

import com.fabrik.mvi.SideEffect
import java.util.regex.Pattern

val NoOpSideEffect = SideEffect<SignupUiState, SignUpIntent> { null }

val ValidateUsername = SideEffect<SignupUiState, SignUpIntent> { state ->
    val error = when {
        state.username.isBlank() -> "Username is required"
        state.username.length < 3 -> "Username must be at least 3 characters"
        else -> null
    }
    SignUpIntent.UsernameValidationError(error)
}

val ValidateEmail = SideEffect<SignupUiState, SignUpIntent> { state ->
    val emailPattern = Pattern.compile(
        "[a-zA-Z0-9\\+\\.\\_\\%\\-\\+]{1,256}" +
                "\\@" +
                "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,64}" +
                "(" +
                "\\." +
                "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,25}" +
                ")+"
    )
    val error = when {
        state.email.isBlank() -> "Email is required"
        !emailPattern.matcher(state.email).matches() -> "Invalid email format"
        else -> null
    }
    SignUpIntent.EmailValidationError(error)
}

val ValidatePassword = SideEffect<SignupUiState, SignUpIntent> { state ->
    val error = when {
        state.password.isBlank() -> "Password is required"
        state.password.length < 8 -> "Password must be at least 8 characters"
        else -> null
    }
    SignUpIntent.PasswordValidationError(error)
}
