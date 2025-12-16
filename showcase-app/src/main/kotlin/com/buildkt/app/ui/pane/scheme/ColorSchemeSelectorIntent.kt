package com.buildkt.app.ui.pane.scheme

import androidx.compose.material3.ColorScheme

sealed interface ColorSchemeSelectorIntent {

    data class ObserveColorScheme(val id: String) : ColorSchemeSelectorIntent

    data class ColorSchemeLoaded(val colorScheme: ColorScheme) : ColorSchemeSelectorIntent
}
