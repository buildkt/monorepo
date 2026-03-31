package com.buildkt.app.ui.pane.settings

import androidx.compose.material3.lightColorScheme
import com.buildkt.app.data.ColorSchemeRepository
import com.buildkt.app.ui.pane.settings.SettingsIntent.ColorSchemeLoaded
import com.buildkt.mvi.observableSideEffect
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

fun observeColorScheme(
    repository: ColorSchemeRepository,
    appId: String,
) = observableSideEffect<SettingsUIState, SettingsIntent> {
    repository
        .colorScheme(appId)
        .map { colorScheme -> ColorSchemeLoaded(colorScheme) }
        .catch { emit(ColorSchemeLoaded(colorScheme = lightColorScheme())) }
}
