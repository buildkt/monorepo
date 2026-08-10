package com.buildkt.pricetrack.feature.accountmenu

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.observableSideEffect
import com.buildkt.mvi.sideEffect
import com.buildkt.pricetrack.domain.repository.AuthRepository
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@MviSideEffects(uiState = AccountMenuUiState::class)
class AccountMenuSideEffects @Inject constructor(
    private val authRepository: AuthRepository
) : AccountMenuSideEffectMap() {
    override val loadAccountInfo = observeSession(authRepository)
    override val logoutClicked = logout(authRepository)
}

private fun observeSession(repository: AuthRepository) = observableSideEffect<AccountMenuUiState, AccountMenuIntent> {
    repository.session.map { AccountMenuIntent.SessionChanged(it) }
}

private fun logout(repository: AuthRepository) = sideEffect<AccountMenuUiState, AccountMenuIntent> { _, _ ->
    repository.logout()
    null
}
