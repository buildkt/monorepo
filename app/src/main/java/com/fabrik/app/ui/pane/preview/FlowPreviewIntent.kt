package com.fabrik.app.ui.pane.preview

import androidx.compose.material3.ColorScheme

sealed interface FlowPreviewIntent {

    object LoadColorSchemes : FlowPreviewIntent

    data class ColorSchemesLoaded(
        val review: ColorScheme,
        val billingInfo: ColorScheme,
        val creditCard: ColorScheme,
        val address: ColorScheme,
    ) : FlowPreviewIntent
}
