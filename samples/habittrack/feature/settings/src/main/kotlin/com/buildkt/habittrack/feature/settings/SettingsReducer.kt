package com.buildkt.habittrack.feature.settings

import com.buildkt.mvi.MviReducer
import com.buildkt.mvi.Reducer

@MviReducer
val SettingsReducer: Reducer<SettingsUiState, SettingsIntent> = Reducer { state, intent ->
    when (intent) {
        is SettingsIntent.SettingsLoaded -> state.copy(settings = intent.settings)

        is SettingsIntent.SaveFailed -> state.copy(saveError = intent.error)

        is SettingsIntent.SaveErrorDismissed -> state.copy(saveError = null)

        // A choice shows as selected once it's saved, together with the app's new theme
        is SettingsIntent.ModeSelected,
        is SettingsIntent.PaletteSelected -> state.copy(saveError = null)

        is SettingsIntent.Load,
        is SettingsIntent.NavigateBack -> state
    }
}
