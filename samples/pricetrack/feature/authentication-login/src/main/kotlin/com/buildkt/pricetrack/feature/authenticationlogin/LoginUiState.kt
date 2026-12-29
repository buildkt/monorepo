package com.buildkt.pricetrack.feature.authenticationlogin

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.buildkt.pricetrack.domain.AppError

@Immutable
data class LoginUiState(
    val email: String = "",
    val emailError: EmailValidationErrorType? = null,

    val password: String = "",
    val passwordError: PasswordValidationErrorType? = null,
    val isPasswordVisible: Boolean = false,

    val error: AppError? = null,
    val isBiometricAvailable: Boolean = false,
    val isGoogleAvailable: Boolean = false,
    /** The server ended the last session: say why the user is here. */
    val isSessionExpired: Boolean = false,
    val isVerificationResent: Boolean = false,
    val isLoading: Boolean = false,
) {
    /** The last login failed only because the account's email isn't confirmed yet. */
    val canResendVerification: Boolean =
        error is AppError.Auth && error.type == AppError.AuthType.EMAIL_NOT_VERIFIED

    val passwordVisualTransformation: VisualTransformation =
        if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation()
}

enum class EmailValidationErrorType {
    REQUIRED,
    INVALID_FORMAT,
}

enum class PasswordValidationErrorType {
    REQUIRED,
    AT_LEAST_8_CHARS,
}
