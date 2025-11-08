package com.fabrik.flow.account

sealed interface ProfileIntent {
    data object OnProfileTapped : ProfileIntent
    data object OnAddressesTapped : ProfileIntent
}
