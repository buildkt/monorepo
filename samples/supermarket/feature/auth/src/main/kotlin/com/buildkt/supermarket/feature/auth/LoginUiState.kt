package com.buildkt.supermarket.feature.auth

import androidx.compose.runtime.Immutable

@Immutable
data class LoginUiState(
    val isLoading: Boolean = false,
    val email: String = "",
    val emailError: String? = null,
    val password: String = "",
    val passwordError: String? = null,
    val passwordVisible: Boolean = false,
    val error: String? = null,
) {
    val isEmailValid: Boolean
        get() = email.isNotBlank() && email.contains("@") && emailError == null

    val isPasswordValid: Boolean
        get() = password.length >= 8 && passwordError == null

    val isFormValid: Boolean
        get() = isEmailValid && isPasswordValid
}
