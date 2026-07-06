package com.buildkt.app.ui.pane.preview

import androidx.compose.material3.ColorScheme
sealed interface FlowPreviewIntent {
    data class LaunchFlow(val flowRoute: String) : FlowPreviewIntent
    data object LoadColorSchemes : FlowPreviewIntent

    data class ColorSchemesLoaded(val creditCard: ColorScheme, val review: ColorScheme, val product: ColorScheme,) :
        FlowPreviewIntent
}
