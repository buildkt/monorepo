package com.buildkt.pricetrack.feature.accountdetail

import com.buildkt.mvi.Reducer

val AccountDetailReducer: Reducer<AccountDetailUiState, AccountDetailIntent> = Reducer { state, intent ->
    when (intent) {
        AccountDetailIntent.LoadAccountDetail -> AccountDetailUiState.Loading
        is AccountDetailIntent.LoadAccountDetailResult.Success -> AccountDetailUiState.Success(
            userId = intent.userId,
            email = "user@example.com" // Placeholder since we don't have it in Session
        )
        is AccountDetailIntent.LoadAccountDetailResult.Failure -> AccountDetailUiState.Error(
            message = intent.error.message ?: "Unknown error"
        )
        AccountDetailIntent.NavigateBack -> state
    }
}
