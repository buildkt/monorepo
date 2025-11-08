package com.fabrik.app.ui.pane.scheme

import androidx.compose.material3.lightColorScheme
import com.fabrik.app.data.ColorSchemeRepository
import com.fabrik.app.ui.pane.scheme.ColorSchemeSelectorIntent.ColorSchemeLoaded
import com.fabrik.mvi.ObservableSideEffect
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

fun ObserveColorScheme(repository: ColorSchemeRepository, appId: String) = ObservableSideEffect<ColorSchemeSelectorUIState, ColorSchemeSelectorIntent> {
    repository
        .colorScheme(appId)
        .map { colorScheme -> ColorSchemeLoaded(colorScheme) }
        .catch { emit(ColorSchemeLoaded(lightColorScheme())) }
}
