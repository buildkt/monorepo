package com.buildkt.feature.account.presentation

import com.buildkt.mvi.TriggersSideEffect

sealed interface ProfileIntent {
    @TriggersSideEffect
    data object OnProfileTapped : ProfileIntent

    @TriggersSideEffect
    data object OnAddressesTapped : ProfileIntent
}
