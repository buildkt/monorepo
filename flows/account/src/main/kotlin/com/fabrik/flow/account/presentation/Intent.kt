package com.fabrik.flow.account.presentation

sealed interface AccountIntent {
    data object OnProfileTapped : AccountIntent
    data object OnAddressesTapped : AccountIntent
}
