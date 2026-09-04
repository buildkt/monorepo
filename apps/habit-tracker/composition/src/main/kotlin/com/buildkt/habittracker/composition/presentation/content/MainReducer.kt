package com.buildkt.habittracker.composition.presentation.content

import com.buildkt.mvi.Reducer

val MainReducer: Reducer<MainUiState, MainIntent> = Reducer { state, intent ->
    when (intent) {
        is MainIntent.SessionUpdate -> state.copy(isAuthenticated = intent.session != null)
        is MainIntent.RouteChanged -> state.copy(showBottomBar = intent.route != "auth")
        else -> state
    }
}
