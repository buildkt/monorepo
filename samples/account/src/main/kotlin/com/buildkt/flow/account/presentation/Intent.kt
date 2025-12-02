package com.buildkt.flow.account.presentation

sealed interface ProfileIntent {
    data object OnProfileTapped : ProfileIntent
    data object OnAddressesTapped : ProfileIntent
}
