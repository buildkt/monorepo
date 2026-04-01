package com.buildkt.feature.signup

import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation

data class SignupUiState(
    val username: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val usernameError: String? = null,
    val emailError: String? = null,
    val phoneNumberError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    val signupError: String? = null,
) {
    val isFormValid: Boolean =
        username.isNotBlank() &&
            email.isNotBlank() &&
            password.isNotBlank() &&
            usernameError == null &&
            emailError == null &&
            phoneNumberError == null &&
            passwordError == null

    val passwordVisualTransformation: VisualTransformation =
        if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation()
}
