package com.buildkt.electronics.feature.auth

import androidx.compose.runtime.Immutable

@Immutable
data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoginMode: Boolean = true,
    val name: String = "",
    val nameError: String? = null,
    val email: String = "",
    val emailError: String? = null,
    val password: String = "",
    val passwordError: String? = null,
    val confirmPassword: String = "",
    val confirmPasswordError: String? = null,
    val error: String? = null,
    val isAuthenticated: Boolean = false,
) {
    val isFormValid: Boolean
        get() = if (isLoginMode) {
            email.isNotBlank() &&
                emailError == null &&
                password.isNotBlank() &&
                passwordError == null
        } else {
            name.isNotBlank() &&
                nameError == null &&
                email.isNotBlank() &&
                emailError == null &&
                password.isNotBlank() &&
                passwordError == null &&
                confirmPassword.isNotBlank() &&
                confirmPasswordError == null
        }
}
