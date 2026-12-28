package com.buildkt.pricetrack.feature.authenticationpasswordreset

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.MIN_PASSWORD_LENGTH

@Immutable
data class ResetPasswordUiState(
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: AppError? = null,
) {
    val canSave: Boolean = password.length >= MIN_PASSWORD_LENGTH && !isLoading

    /** The link can't be used again, whatever password is typed: the user needs a new one. */
    val isLinkExpired: Boolean = error is AppError.Auth && error.type == AppError.AuthType.LINK_EXPIRED

    val passwordVisualTransformation: VisualTransformation =
        if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation()
}
