package com.buildkt.app.ui.pane.settings

import androidx.compose.material3.ColorScheme

sealed interface SettingsIntent {

    data class ObserveColorScheme(val id: String) : SettingsIntent

    data class ColorSchemeLoaded(val colorScheme: ColorScheme) : SettingsIntent
}
