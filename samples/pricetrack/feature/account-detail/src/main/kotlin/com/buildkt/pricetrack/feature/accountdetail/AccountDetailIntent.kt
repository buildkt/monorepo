package com.buildkt.pricetrack.feature.accountdetail

sealed interface AccountDetailIntent {
    data object LoadAccountDetail : AccountDetailIntent
    data object NavigateBack : AccountDetailIntent

    sealed interface LoadAccountDetailResult : AccountDetailIntent {
        data class Success(val userId: String) : LoadAccountDetailResult
        data class Failure(val error: Throwable) : LoadAccountDetailResult
    }
}
