package com.buildkt.app.ui.pane.preview

import androidx.compose.material3.ColorScheme
import com.buildkt.material3.components.TopAppBar

sealed interface FlowPreviewIntent {

    object LoadColorSchemes : FlowPreviewIntent

    object LoadTopBars : FlowPreviewIntent

    data class ColorSchemesLoaded(
        val review: ColorScheme,
        val billingInfo: ColorScheme,
        val creditCard: ColorScheme,
        val address: ColorScheme,
    ) : FlowPreviewIntent

    data class TopBarsLoaded(
        val review: TopAppBar,
        val billingInfo: TopAppBar,
        val creditCard: TopAppBar,
        val address: TopAppBar,
    ) : FlowPreviewIntent
}
