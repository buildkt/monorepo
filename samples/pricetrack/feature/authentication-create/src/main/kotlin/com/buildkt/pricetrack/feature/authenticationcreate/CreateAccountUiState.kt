package com.buildkt.pricetrack.feature.authenticationcreate

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.buildkt.pricetrack.domain.AppError

@Immutable
data class CreateAccountUiState(
    val email: String = "",
    val emailError: EmailValidationErrorType? = null,

    val password: String = "",
    val passwordError: PasswordValidationErrorType? = null,
    val isPasswordVisible: Boolean = false,

    /** The account exists; the user still has to open the link emailed to them. */
    val isAwaitingVerification: Boolean = false,
    val isVerificationResent: Boolean = false,

    val isLoading: Boolean = false,
    val error: AppError? = null,
) {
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
