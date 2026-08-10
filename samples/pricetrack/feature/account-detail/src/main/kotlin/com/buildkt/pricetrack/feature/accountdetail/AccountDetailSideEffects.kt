package com.buildkt.pricetrack.feature.accountdetail

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.sideEffect
import com.buildkt.pricetrack.domain.repository.AuthRepository
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

@MviSideEffects(uiState = AccountDetailUiState::class)
class AccountDetailSideEffects @Inject constructor(
    private val authRepository: AuthRepository
) : AccountDetailSideEffectMap() {
    override val loadAccountDetail = loadDetail(authRepository)
}

private fun loadDetail(repository: AuthRepository) = sideEffect<AccountDetailUiState, AccountDetailIntent> { _, _ ->
    try {
        val session = repository.session.firstOrNull()
        if (session != null) {
            AccountDetailIntent.LoadAccountDetailResult.Success(userId = session.userId)
        } else {
            AccountDetailIntent.LoadAccountDetailResult.Failure(IllegalStateException("No session found"))
        }
    } catch (e: Exception) {
        AccountDetailIntent.LoadAccountDetailResult.Failure(e)
    }
}
