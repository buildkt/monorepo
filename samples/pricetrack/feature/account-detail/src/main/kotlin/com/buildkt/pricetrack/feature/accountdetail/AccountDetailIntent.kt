package com.buildkt.pricetrack.feature.accountdetail

import com.buildkt.pricetrack.domain.AppError

sealed interface AccountDetailIntent {
    data object LoadAccountDetail : AccountDetailIntent
    data object NavigateBack : AccountDetailIntent

    sealed interface LoadAccountDetailResult : AccountDetailIntent {
        data class Success(val userId: String, val email: String?) : LoadAccountDetailResult
        data class Failure(val error: AppError) : LoadAccountDetailResult
    }
}
