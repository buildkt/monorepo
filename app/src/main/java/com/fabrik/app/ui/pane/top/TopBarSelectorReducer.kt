package com.fabrik.app.ui.pane.top

import com.fabrik.app.data.ColorSchemeRepository
import com.fabrik.mvi.Reducer
import com.fabrik.mvi.toReducerResult

fun topBarSelectorReducer(
    colorSchemeRepository: ColorSchemeRepository,
) = Reducer<TopBarSelectorUiState, TopBarSelectorIntent> { state, intent ->
    when (intent) {

        is TopBarSelectorIntent.ObserveColorScheme -> state
            .toReducerResult(sideEffect = ObserveColorScheme(colorSchemeRepository, appId = intent.id))

        is TopBarSelectorIntent.ColorSchemeLoaded -> state
            .copy(
                firstColor = intent.colorScheme.primary,
                secondColor = intent.colorScheme.onSurface,
                thirdColor = intent.colorScheme.surface,
            )
            .toReducerResult()
    }
}
