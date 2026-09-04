package com.buildkt.habittracker.feature.profile

import com.buildkt.mvi.Reducer

val ProfileReducer: Reducer<ProfileUiState, ProfileIntent> = Reducer { state, intent ->
    when (intent) {
        is ProfileIntent.Logout -> state.copy(isLoading = true)
    }
}
