package com.buildkt.app.ui.pane.preview

import com.buildkt.mvi.Reducer

val flowPreviewReducer = Reducer<FlowPreviewUIState, FlowPreviewIntent> { state, intent ->
    when (intent) {
        is FlowPreviewIntent.ColorSchemesLoaded -> state.copy(
            review = state.review.copy(colorScheme = intent.review),
            product = state.product.copy(colorScheme = intent.product),
            creditCard = state.creditCard.copy(colorScheme = intent.creditCard),
            address = state.address.copy(colorScheme = intent.address),
        )

        else -> state
    }
}
