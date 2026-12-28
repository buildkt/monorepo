package com.buildkt.pricetrack.feature.authenticationemailverify

import com.buildkt.mvi.MviReducer
import com.buildkt.mvi.Reducer

@MviReducer
val VerifyEmailReducer: Reducer<VerifyEmailUiState, VerifyEmailIntent> = Reducer { state, intent ->
    when (intent) {
        is VerifyEmailIntent.NavigateToLogin -> state
        is VerifyEmailIntent.Verify -> state.copy(isStarted = true)
        is VerifyEmailIntent.Retry -> state.copy(error = null)
        is VerifyEmailIntent.VerifyResult.Success -> state
        is VerifyEmailIntent.VerifyResult.Failure -> state.copy(error = intent.error)
    }
}
