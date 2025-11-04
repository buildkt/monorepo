package com.fabrik.flow.account.presentation

import com.fabrik.flow.account.presentation.AccountIntent.OnAddressesTapped
import com.fabrik.flow.account.presentation.AccountIntent.OnProfileTapped
import com.fabrik.mvi.GenerateViewModel
import com.fabrik.mvi.Reducer
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject

@GenerateViewModel
class AccountReducer @AssistedInject constructor() : Reducer<AccountUiState, AccountIntent>() {

    @AssistedFactory
    interface Factory {
        fun create(): AccountReducer
    }

    override fun AccountUiState.reduce(intent: AccountIntent): AccountUiState {
        return this
    }

    override fun sideEffect(state: AccountUiState, intent: AccountIntent) = when (intent) {
        OnProfileTapped -> NavigationToAddressSideEffect
        OnAddressesTapped -> NavigationToEditProfileSideEffect
    }
}
