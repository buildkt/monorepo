package com.buildkt.pricetrack.feature.accountdetail

import com.buildkt.mvi.Reducer

val AccountDetailReducer: Reducer<AccountDetailUiState, AccountDetailIntent> = Reducer { state, intent ->
    when (intent) {
        AccountDetailIntent.LoadAccountDetail -> state.copy(
            isLoading = true,
            loadError = null
        )
        is AccountDetailIntent.LoadAccountDetailResult.Success -> state.copy(
            isLoading = false,
            userId = intent.userId,
            email = "user@example.com", // Placeholder since we don't have it in Session
            loadError = null,
        )
        is AccountDetailIntent.LoadAccountDetailResult.Failure -> state.copy(
            isLoading = false,
            loadError = intent.error
        )
        AccountDetailIntent.NavigateBack -> state
    }
}
