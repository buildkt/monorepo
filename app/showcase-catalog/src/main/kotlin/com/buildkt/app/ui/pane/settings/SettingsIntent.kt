package com.buildkt.app.ui.pane.settings

import androidx.compose.material3.ColorScheme
import com.buildkt.mvi.TriggersSideEffect

sealed interface SettingsIntent {
    @TriggersSideEffect
    data class ObserveColorScheme(val id: String) : SettingsIntent

    data class ColorSchemeLoaded(val colorScheme: ColorScheme) : SettingsIntent
}
