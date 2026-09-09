package com.buildkt.pricetrack.feature.accountmenu

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.observableSideEffect
import com.buildkt.mvi.sideEffect
import com.buildkt.pricetrack.domain.repository.AuthRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.map

@MviSideEffects(uiState = AccountMenuUiState::class)
class AccountMenuSideEffects @Inject constructor(private val authRepository: AuthRepository) :
    AccountMenuSideEffectMap() {

    override val loadBiometricSettings get() = observeBiometricSettings(authRepository)

    override val loadAccountInfo = observeSession(authRepository)

    override val logoutClicked = logout(authRepository)

    override val setBiometricEnabled get() = setBiometricEnabled(authRepository)
}

private fun observeBiometricSettings(repository: AuthRepository) =
    observableSideEffect<AccountMenuUiState, AccountMenuIntent> {
        repository.isBiometricEnabled.map { AccountMenuIntent.BiometricEnabledChanged(enabled = it) }
    }

private fun observeSession(repository: AuthRepository) = observableSideEffect<AccountMenuUiState, AccountMenuIntent> {
    repository.session.map { AccountMenuIntent.SessionChanged(it) }
}

private fun logout(repository: AuthRepository) = sideEffect<AccountMenuUiState, AccountMenuIntent> { _, _ ->
    repository.logout()

    // Don't notify the user about the result of the operation.
    null
}

private fun setBiometricEnabled(repository: AuthRepository) = sideEffect<AccountMenuUiState, AccountMenuIntent> {
        _,
        intent
    ->
    if (intent is AccountMenuIntent.SetBiometricEnabled) {
        repository.setBiometricEnabled(intent.enabled)
    }

    // Don't notify the user about the result of the operation.
    null
}
