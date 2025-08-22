package com.fabrik.app.ui.pane.top

import androidx.compose.material3.ColorScheme

sealed interface TopBarSelectorIntent {

    data class ObserveColorScheme(val id: String) : TopBarSelectorIntent

    data class ColorSchemeLoaded(val colorScheme: ColorScheme) : TopBarSelectorIntent
}
