package com.buildkt.pricetrack.feature.authenticationemailverify

import com.buildkt.pricetrack.domain.AppError

sealed interface VerifyEmailIntent {

    data object NavigateToLogin : VerifyEmailIntent

    /** Uses the [token] of the emailed link. Safe to send again when the screen is recreated. */
    data class Verify(val token: String) : VerifyEmailIntent

    /** Tries again after a failure that wasn't the link's fault. */
    data class Retry(val token: String) : VerifyEmailIntent

    sealed interface VerifyResult : VerifyEmailIntent {

        data object Success : VerifyResult

        data class Failure(val error: AppError) : VerifyResult
    }
}
