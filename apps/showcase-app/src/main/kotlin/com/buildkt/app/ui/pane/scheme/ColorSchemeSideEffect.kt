package com.buildkt.app.ui.pane.scheme

import androidx.compose.material3.lightColorScheme
import com.buildkt.app.data.ColorSchemeRepository
import com.buildkt.app.ui.pane.scheme.ColorSchemeSelectorIntent.ColorSchemeLoaded
import com.buildkt.mvi.observableSideEffect
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

fun observeColorScheme(
    repository: ColorSchemeRepository,
    appId: String,
) = observableSideEffect<ColorSchemeSelectorUIState, ColorSchemeSelectorIntent> {
    repository
        .colorScheme(appId)
        .map { colorScheme -> ColorSchemeLoaded(colorScheme) }
        .catch { emit(ColorSchemeLoaded(lightColorScheme())) }
}
