package com.buildkt.pricetrack.composition.presentation

import com.buildkt.mvi.Reducer

val MainReducer = Reducer<MainUiState, MainIntent> { state, intent ->
    when (intent) {
        MainIntent.ListenSessionUpdates -> state.copy(isAuthenticated = false)
        is MainIntent.SessionUpdate -> state.copy(isAuthenticated = intent.session != null)
    }
}
