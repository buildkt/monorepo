package com.fabrik.app.ui.pane.top

import androidx.compose.material3.lightColorScheme
import com.fabrik.app.data.ColorSchemeRepository
import com.fabrik.app.ui.pane.top.TopBarSelectorIntent.ColorSchemeLoaded
import com.fabrik.mvi.ObservableSideEffect
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

fun ObserveColorScheme(repository: ColorSchemeRepository, appId: String) = ObservableSideEffect<TopBarSelectorUiState, TopBarSelectorIntent> {
    repository
        .colorScheme(appId)
        .map { colorScheme -> ColorSchemeLoaded(colorScheme) }
        .catch { emit(ColorSchemeLoaded(colorScheme = lightColorScheme())) }
}
