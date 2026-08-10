package com.buildkt.pricetrack.composition.presentation

import com.buildkt.mvi.Reducer

val MainReducer = Reducer<MainUiState, MainIntent> { state, intent ->
    when (intent) {
        is MainIntent.ListenSessionUpdates -> state.copy(isAuthenticated = false)

        is MainIntent.TabSelected -> when (state.selectedTab) {
            intent.tab -> state
            else -> state.copy(selectedTab = intent.tab)
        }

        is MainIntent.SessionUpdate -> state.copy(isAuthenticated = intent.session != null)
    }
}
