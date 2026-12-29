package com.buildkt.habittrack.composition.presentation.content

import com.buildkt.mvi.MviReducer
import com.buildkt.mvi.Reducer

@MviReducer
val MainReducer: Reducer<MainUiState, MainIntent> = Reducer { state, intent ->
    when (intent) {
        is MainIntent.ObserveSettings -> state

        is MainIntent.SettingsChanged -> state.copy(settings = intent.settings)

        // The tab is selected once its screen opens, so the bar always shows where the user is
        is MainIntent.TabSelected -> state

        is MainIntent.DestinationChanged -> state.copy(selectedTab = intent.tab)
    }
}
