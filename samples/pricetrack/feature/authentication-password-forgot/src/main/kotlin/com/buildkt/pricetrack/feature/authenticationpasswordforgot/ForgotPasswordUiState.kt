package com.buildkt.pricetrack.feature.authenticationpasswordforgot

import androidx.compose.runtime.Immutable
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.isValidEmail

@Immutable
data class ForgotPasswordUiState(
    val email: String = "",
    val isLoading: Boolean = false,
    /** The request went through: if the account exists, the email is on its way. */
    val isRequested: Boolean = false,
    val error: AppError? = null,
) {
    val canRequest: Boolean = isValidEmail(email.trim()) && !isLoading
}
