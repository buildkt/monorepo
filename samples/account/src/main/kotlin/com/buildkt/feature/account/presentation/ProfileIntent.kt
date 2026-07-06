package com.buildkt.feature.account.presentation

sealed interface ProfileIntent {
    data object OnProfileTapped : ProfileIntent
    data object OnAddressesTapped : ProfileIntent
}
