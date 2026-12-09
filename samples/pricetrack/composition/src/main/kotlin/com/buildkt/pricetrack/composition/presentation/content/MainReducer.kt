package com.buildkt.pricetrack.composition.presentation.content

import com.buildkt.mvi.MviReducer
import com.buildkt.mvi.Reducer

@MviReducer
val MainReducer = Reducer<MainUiState, MainIntent> { state, intent ->
    when (intent) {
        is MainIntent.ListenSessionUpdates -> state

        is MainIntent.TabSelected -> when (state.selectedTab) {
            intent.tab -> state
            else -> state.copy(selectedTab = intent.tab)
        }

        is MainIntent.SessionUpdate -> state.copy(isAuthenticated = intent.session != null)

        // The bottom bar shows on the tabs' root screens only.
        is MainIntent.DestinationChanged -> state.copy(showBottomBar = intent.tab != null)
    }
}
