package com.buildkt.pricetrack.composition.presentation.content

import com.buildkt.mvi.MviReducer
import com.buildkt.mvi.Reducer

@MviReducer
val MainReducer = Reducer<MainUiState, MainIntent> { state, intent ->
    when (intent) {
        is MainIntent.ListenSessionUpdates -> state

        // With the session known there is a navigation graph, and the side effect opens the link right away.
        is MainIntent.LinkOpened -> when (state.isAuthenticated) {
            null -> state.copy(pendingLink = intent.url)
            else -> state
        }

        is MainIntent.TabSelected -> when (state.selectedTab) {
            intent.tab -> state
            else -> state.copy(selectedTab = intent.tab)
        }

        is MainIntent.SessionUpdate -> state.copy(
            isAuthenticated = intent.session != null,
            // Signed out, the link opens instead of login; signed in, once the start screen is up
            pendingLink = state.pendingLink.takeIf { intent.session != null },
        )

        // The bottom bar shows on the tabs' root screens only.
        is MainIntent.DestinationChanged -> state.copy(
            showBottomBar = intent.tab != null,
            pendingLink = state.pendingLink.takeIf { intent.tab == null },
        )
    }
}
