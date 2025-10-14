package com.fabrik.app.ui.pane.preview

import com.fabrik.app.data.ColorSchemeRepository
import com.fabrik.mvi.Reducer

class FlowPreviewReducer(private val repository: ColorSchemeRepository): Reducer<FlowPreviewUIState, FlowPreviewIntent>() {

    override fun FlowPreviewUIState.reduce(intent: FlowPreviewIntent) = when (intent) {
        FlowPreviewIntent.LoadColorSchemes -> this
        is FlowPreviewIntent.ColorSchemesLoaded -> copy(
            review = review.copy(colorScheme = intent.review),
            billingInfo = billingInfo.copy(colorScheme = intent.billingInfo),
            creditCard = creditCard.copy(colorScheme = intent.creditCard),
            address = address.copy(colorScheme = intent.address),
        )
    }

    override fun sideEffect(state: FlowPreviewUIState, intent: FlowPreviewIntent) = when (intent) {
        FlowPreviewIntent.LoadColorSchemes -> observeColorSchemes(repository)
        is FlowPreviewIntent.ColorSchemesLoaded -> null
    }
}
