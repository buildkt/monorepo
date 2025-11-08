package com.fabrik.app.ui.pane.scheme

import com.fabrik.app.data.ColorSchemeRepository
import com.fabrik.mvi.Reducer

class ColorSchemeSelectorReducer(private val repository: ColorSchemeRepository, ): Reducer<ColorSchemeSelectorUIState, ColorSchemeSelectorIntent>() {

    override fun ColorSchemeSelectorUIState.reduce(intent: ColorSchemeSelectorIntent) = when (intent) {
        is ColorSchemeSelectorIntent.ObserveColorScheme -> this
        is ColorSchemeSelectorIntent.ColorSchemeLoaded -> copy(
            firstColor = ColorUiState(color = intent.colorScheme.primary, name = "Primary"),
            secondColor = ColorUiState(color = intent.colorScheme.onSurface, name = "On surface"),
            thirdColor = ColorUiState(color = intent.colorScheme.surface, name = "Surface"),
        )
    }

    override fun sideEffect(state: ColorSchemeSelectorUIState, intent: ColorSchemeSelectorIntent) = when (intent) {
        is ColorSchemeSelectorIntent.ObserveColorScheme -> ObserveColorScheme(repository, appId = intent.id)
        is ColorSchemeSelectorIntent.ColorSchemeLoaded -> null
    }
}
