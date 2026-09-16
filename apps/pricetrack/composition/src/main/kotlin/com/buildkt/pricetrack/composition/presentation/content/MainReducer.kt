package com.buildkt.pricetrack.composition.presentation.content

import com.buildkt.mvi.Reducer
import com.buildkt.pricetrack.composition.navigation.PriceTrackRoute

val MainReducer = Reducer<MainUiState, MainIntent> { state, intent ->
    when (intent) {
        is MainIntent.ListenSessionUpdates -> state

        is MainIntent.TabSelected -> when (state.selectedTab) {
            intent.tab -> state
            else -> state.copy(selectedTab = intent.tab)
        }

        is MainIntent.SessionUpdate -> state.copy(isAuthenticated = intent.session != null)

        is MainIntent.RouteChanged -> state.copy(
            showBottomBar = intent.route in setOf(PriceTrackRoute.ProductList.route, PriceTrackRoute.AccountMenu.route)
        )
    }
}
