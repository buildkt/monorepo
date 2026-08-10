package com.buildkt.pricetrack.feature.accountmenu

import com.buildkt.mvi.Reducer

val AccountMenuReducer: Reducer<AccountMenuUiState, AccountMenuIntent> = Reducer { state, intent ->
    when (intent) {
        is AccountMenuIntent.SessionChanged -> state.copy(
            isLoggedIn = intent.session != null,
            userId = intent.session?.userId
        )
        AccountMenuIntent.LoadAccountInfo,
        AccountMenuIntent.LoginClicked,
        AccountMenuIntent.LogoutClicked,
        AccountMenuIntent.ViewProfileClicked -> state
    }
}
