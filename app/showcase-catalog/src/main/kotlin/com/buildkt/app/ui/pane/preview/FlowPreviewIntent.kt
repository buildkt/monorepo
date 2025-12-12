package com.buildkt.app.ui.pane.preview

import androidx.compose.material3.ColorScheme
import com.buildkt.mvi.TriggersSideEffect

sealed interface FlowPreviewIntent {
    @TriggersSideEffect
    data class LaunchFlow(val flowRoute: String): FlowPreviewIntent
    @TriggersSideEffect
    data object LoadColorSchemes : FlowPreviewIntent

    data class ColorSchemesLoaded(
        val review: ColorScheme,
        val product: ColorScheme,
        val creditCard: ColorScheme,
        val address: ColorScheme,
    ) : FlowPreviewIntent
}
