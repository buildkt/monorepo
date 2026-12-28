package com.buildkt.pricetrack.feature.authenticationpasswordforgot

import com.buildkt.pricetrack.domain.AppError

sealed interface ForgotPasswordIntent {

    data class EmailChanged(val email: String) : ForgotPasswordIntent

    data object NavigateBack : ForgotPasswordIntent

    data object RequestReset : ForgotPasswordIntent

    sealed interface RequestResetResult : ForgotPasswordIntent {

        data object Success : RequestResetResult

        data class Failure(val error: AppError) : RequestResetResult
    }
}
