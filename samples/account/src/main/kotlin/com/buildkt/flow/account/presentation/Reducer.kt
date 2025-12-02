package com.buildkt.flow.account.presentation

import com.buildkt.mvi.Reducer

class ProfileReducer(
    private val sideEffects: ProfileSideEffects,
) : Reducer<ProfileUiState, ProfileIntent>() {

    override fun ProfileUiState.reduce(intent: ProfileIntent): ProfileUiState {
        return this
    }

    override fun sideEffect(state: ProfileUiState, intent: ProfileIntent) = when (intent) {
        ProfileIntent.OnAddressesTapped -> sideEffects.navigateToAddress
        ProfileIntent.OnProfileTapped -> sideEffects.navigateToEditProfile
    }
}
