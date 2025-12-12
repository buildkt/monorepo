//package com.buildkt.app.ui.pane.scheme
//
//import com.buildkt.app.data.ColorSchemeRepository
//import com.buildkt.mvi.Reducer
//
//class ColorSchemeSelectorReducer(private val repository: ColorSchemeRepository, ): Reducer<ColorSchemeSelectorUIState, ColorSchemeSelectorIntent>() {
//
//    override fun ColorSchemeSelectorUIState.reduce(intent: ColorSchemeSelectorIntent) = when (intent) {
//        is ColorSchemeSelectorIntent.ObserveColorScheme -> this
//        is ColorSchemeSelectorIntent.ColorSchemeLoaded -> copy(
//            firstColor = ColorUiState(color = intent.colorScheme.primary, name = "Primary"),
//            secondColor = ColorUiState(color = intent.colorScheme.onSurface, name = "On surface"),
//            thirdColor = ColorUiState(color = intent.colorScheme.surface, name = "Surface"),
//        )
//    }
//
//    override fun sideEffect(state: ColorSchemeSelectorUIState, intent: ColorSchemeSelectorIntent) = when (intent) {
//        is ColorSchemeSelectorIntent.ObserveColorScheme -> ObserveColorScheme(repository, appId = intent.id)
//        is ColorSchemeSelectorIntent.ColorSchemeLoaded -> null
//    }
//}
