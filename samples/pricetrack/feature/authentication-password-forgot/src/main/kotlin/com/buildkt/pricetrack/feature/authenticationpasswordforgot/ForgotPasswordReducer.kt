package com.buildkt.pricetrack.feature.authenticationpasswordforgot

import com.buildkt.mvi.MviReducer
import com.buildkt.mvi.Reducer

@MviReducer
val ForgotPasswordReducer: Reducer<ForgotPasswordUiState, ForgotPasswordIntent> = Reducer { state, intent ->
    when (intent) {
        is ForgotPasswordIntent.EmailChanged -> state.copy(email = intent.email, error = null)

        is ForgotPasswordIntent.NavigateBack -> state

        is ForgotPasswordIntent.RequestReset -> state.copy(isLoading = true, error = null)

        is ForgotPasswordIntent.RequestResetResult.Success -> state.copy(isLoading = false, isRequested = true)

        is ForgotPasswordIntent.RequestResetResult.Failure -> state.copy(isLoading = false, error = intent.error)
    }
}
