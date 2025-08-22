package com.fabrik.app.ui.pane.scheme

import com.fabrik.app.data.ColorSchemeRepository
import com.fabrik.mvi.Reducer
import com.fabrik.mvi.toReducerResult

fun colorSchemeSelectorReducer(
    colorSchemeRepository: ColorSchemeRepository,
) = Reducer<ColorSchemeSelectorUIState, ColorSchemeSelectorIntent> { state, intent ->
    when (intent) {

        is ColorSchemeSelectorIntent.ObserveColorScheme -> state
            .toReducerResult(sideEffect = ObserveColorScheme(colorSchemeRepository, appId = intent.id))

        is ColorSchemeSelectorIntent.ColorSchemeLoaded -> state
            .copy(
                firstColor = ColorUiState(color = intent.colorScheme.primary, name = "Primary"),
                secondColor = ColorUiState(color = intent.colorScheme.onSurface, name = "On surface"),
                thirdColor = ColorUiState(color = intent.colorScheme.surface, name = "Surface"),
            )
            .toReducerResult()
    }
}
