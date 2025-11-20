package com.fabrik.app.ui.pane.settings

import com.fabrik.app.data.ColorSchemeRepository
import com.fabrik.mvi.Reducer
import com.fabrik.mvi.SideEffect

class SettingsReducer(private val repository: ColorSchemeRepository) :Reducer<SettingsUIState, SettingsIntent>() {

    override fun SettingsUIState.reduce(intent: SettingsIntent) = when (intent) {
        is SettingsIntent.ObserveColorScheme -> this
        is SettingsIntent.ColorSchemeLoaded -> copy(
            firstColor = intent.colorScheme.primary,
            secondColor = intent.colorScheme.onSurface,
            thirdColor = intent.colorScheme.surface,
        )
    }

    override fun sideEffect(state: SettingsUIState, intent: SettingsIntent) = when (intent) {
        is SettingsIntent.ObserveColorScheme -> ObserveColorScheme(repository, appId = intent.id)
        is SettingsIntent.ColorSchemeLoaded -> null
    }

}
