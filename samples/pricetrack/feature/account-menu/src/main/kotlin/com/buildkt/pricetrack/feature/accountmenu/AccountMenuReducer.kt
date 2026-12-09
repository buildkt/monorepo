package com.buildkt.pricetrack.feature.accountmenu

import com.buildkt.mvi.MviReducer
import com.buildkt.mvi.Reducer

@MviReducer
val AccountMenuReducer: Reducer<AccountMenuUiState, AccountMenuIntent> = Reducer { state, intent ->
    when (intent) {
        is AccountMenuIntent.BiometricEnabledChanged -> state.copy(
            isBiometricEnabled = intent.enabled
        )
        is AccountMenuIntent.LoadBiometricSettings,
        is AccountMenuIntent.LogoutClicked,
        is AccountMenuIntent.SetBiometricEnabled,
        is AccountMenuIntent.ViewProfileClicked -> state
    }
}
