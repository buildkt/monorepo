package com.buildkt.electronics.feature.auth

import com.buildkt.electronics.domain.repository.UserRepository
import com.buildkt.mvi.sideEffect

val validateName = sideEffect<AuthUiState, AuthIntent> { state, _ ->
    val error = when {
        state.name.isBlank() -> "Name is required"
        state.name.length < 2 -> "Name must be at least 2 characters"
        state.name.length > 50 -> "Name must be less than 50 characters"
        else -> null
    }
    AuthIntent.NameValidationResult(error)
}

val validateEmail = sideEffect<AuthUiState, AuthIntent> { state, _ ->
    val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$".toRegex()
    val error = when {
        state.email.isBlank() -> "Email is required"
        !state.email.matches(emailRegex) -> "Invalid email format"
        else -> null
    }
    AuthIntent.EmailValidationResult(error)
}

val validatePassword = sideEffect<AuthUiState, AuthIntent> { state, _ ->
    val error = when {
        state.password.isBlank() -> "Password is required"
        state.password.length < 6 -> "Password must be at least 6 characters"
        else -> null
    }
    AuthIntent.PasswordValidationResult(error)
}

val validateConfirmPassword = sideEffect<AuthUiState, AuthIntent> { state, _ ->
    val error = when {
        state.confirmPassword.isBlank() -> "Please confirm your password"
        state.confirmPassword != state.password -> "Passwords do not match"
        else -> null
    }
    AuthIntent.ConfirmPasswordValidationResult(error)
}

fun authenticate(
    userRepository: UserRepository,
) = sideEffect<AuthUiState, AuthIntent> { state, _ ->
    try {
        val result = if (state.isLoginMode) {
            userRepository.login(state.email, state.password)
        } else {
            userRepository.register(state.name, state.email, state.password)
        }

        result.fold(
            onSuccess = { AuthIntent.AuthResult.Success },
            onFailure = { AuthIntent.AuthResult.Failure(it.message ?: "Authentication failed") },
        )
    } catch (e: Exception) {
        AuthIntent.AuthResult.Failure(e.message ?: "An error occurred")
    }
}
