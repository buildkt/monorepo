package com.fabrik.app.ui.pane.color

import com.fabrik.app.data.ColorSchemeRepository
import com.fabrik.mvi.Reducer
import com.fabrik.mvi.toReducerResult

fun colorSelectorReducer(
    colorSchemeRepository: ColorSchemeRepository,
) = Reducer<ColorSelectorUIState, ColorSelectorIntent> { state, intent ->
    when (intent) {
        is ColorSelectorIntent.ColorChanged -> state
            .copy(draftColor = intent.colorHexValue,)
            .toReducerResult(sideEffect = validateHexColor(hex = intent.colorHexValue.text))

        is ColorSelectorIntent.ValidationFailed -> state
            .copy(error = intent.error,)
            .toReducerResult()

        is ColorSelectorIntent.ValidationSucceeded -> state
            .copy(color = intent.newColor, error = null,)
            .toReducerResult()

        is ColorSelectorIntent.SaveColor -> state
            .copy(loading = true,)
            .toReducerResult(sideEffect = saveColor(colorSchemeRepository))

        is ColorSelectorIntent.ColorSaved -> state
            .copy(loading = false, isSaved = true)
            .toReducerResult()

        is ColorSelectorIntent.ColorSavedConsumed -> state
            .copy(isSaved = false)
            .toReducerResult()
    }
}
