package com.buildkt.pricetrack.composition.presentation.content

import com.buildkt.mvi.Reducer

val MainReducer = Reducer<MainUiState, MainIntent> { state, intent ->
    when (intent) {
        is MainIntent.ListenSessionUpdates -> state

        is MainIntent.TabSelected -> when (state.selectedTab) {
            intent.tab -> state
            else -> state.copy(selectedTab = intent.tab)
        }

        is MainIntent.SessionUpdate -> state.copy(isAuthenticated = intent.session != null)

        is MainIntent.RouteChanged -> state.copy(currentRoute = intent.route)
    }
}
