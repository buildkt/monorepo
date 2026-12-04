package com.buildkt.pricetrack.feature.accountdetail

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.sideEffect
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.AppErrorException
import com.buildkt.pricetrack.domain.repository.AuthRepository
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.firstOrNull

@MviSideEffects(uiState = AccountDetailUiState::class)
class AccountDetailSideEffects @Inject constructor(private val authRepository: AuthRepository) :
    AccountDetailSideEffectMap() {
    override val loadAccountDetail = loadDetail(authRepository)
}

private fun loadDetail(repository: AuthRepository) = sideEffect<AccountDetailUiState, AccountDetailIntent> { _, _ ->
    try {
        val session = repository.session.firstOrNull()
        if (session != null) {
            AccountDetailIntent.LoadAccountDetailResult.Success(userId = session.userId, email = session.email)
        } else {
            AccountDetailIntent.LoadAccountDetailResult.Failure(
                AppError.Unknown(IllegalStateException("No session found"))
            )
        }
    } catch (e: AppErrorException) {
        AccountDetailIntent.LoadAccountDetailResult.Failure(e.error)
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        AccountDetailIntent.LoadAccountDetailResult.Failure(AppError.Unknown(e))
    }
}
