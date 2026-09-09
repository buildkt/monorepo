package com.buildkt.pricetrack.feature.accountmenu

import com.buildkt.mvi.Reducer

val AccountMenuReducer: Reducer<AccountMenuUiState, AccountMenuIntent> = Reducer { state, intent ->
    when (intent) {
        is AccountMenuIntent.SessionChanged -> state.copy(
            isLoggedIn = intent.session != null,
        )
        is AccountMenuIntent.BiometricEnabledChanged -> state.copy(
            isBiometricEnabled = intent.enabled
        )
        is AccountMenuIntent.LoadAccountInfo,
        is AccountMenuIntent.LoadBiometricSettings,
        is AccountMenuIntent.LoginClicked,
        is AccountMenuIntent.LogoutClicked,
        is AccountMenuIntent.SetBiometricEnabled,
        is AccountMenuIntent.ViewProfileClicked -> state
    }
}
