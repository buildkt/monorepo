package com.buildkt.habit.feature.settings

import com.buildkt.mvi.Reducer

fun settingsReducer(): Reducer<SettingsUiState, SettingsIntent> = Reducer { state, intent ->
    when (intent) {
        is SettingsIntent.PaneLaunched -> state
        is SettingsIntent.SetupProgressLoaded -> state.copy(setupProgress = intent.setupProgress)
        is SettingsIntent.HabitsTabClicked,
        is SettingsIntent.AnalyticsTabClicked -> state
    }
}
