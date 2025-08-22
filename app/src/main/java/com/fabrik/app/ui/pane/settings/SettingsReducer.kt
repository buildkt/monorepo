package com.fabrik.app.ui.pane.settings

import com.fabrik.app.data.ColorSchemeRepository
import com.fabrik.mvi.Reducer
import com.fabrik.mvi.toReducerResult

fun settingsReducer(
    colorSchemeRepository: ColorSchemeRepository,
) = Reducer<SettingsUIState, SettingsIntent> { state, intent ->
    when (intent) {

        is SettingsIntent.ObserveColorScheme -> state
            .toReducerResult(sideEffect = ObserveColorScheme(colorSchemeRepository, appId = intent.id))

        is SettingsIntent.ColorSchemeLoaded -> state
            .copy(
                firstColor = intent.colorScheme.primary,
                secondColor = intent.colorScheme.onSurface,
                thirdColor = intent.colorScheme.surface,
            )
            .toReducerResult()
    }
}
