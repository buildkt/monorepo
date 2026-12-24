package com.buildkt.pricetrack.feature.authenticationemailverify

import androidx.compose.runtime.Immutable
import com.buildkt.pricetrack.domain.AppError

@Immutable
data class VerifyEmailUiState(
    /** The link was already sent to the server. It works only once, so a rotation must not send it again. */
    val isStarted: Boolean = false,
    val error: AppError? = null,
) {
    val isLinkExpired: Boolean = error is AppError.Auth && error.type == AppError.AuthType.LINK_EXPIRED
}
