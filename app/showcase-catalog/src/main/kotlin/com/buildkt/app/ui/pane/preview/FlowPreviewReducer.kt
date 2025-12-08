package com.buildkt.app.ui.pane.preview

import com.buildkt.app.data.ColorSchemeRepository
import com.buildkt.app.data.TopAppBarRepository
import com.buildkt.mvi.Reducer

class FlowPreviewReducer(
    private val colorSchemeRepository: ColorSchemeRepository,
    private val topAppBarRepository: TopAppBarRepository
): Reducer<FlowPreviewUIState, FlowPreviewIntent>() {

    override fun FlowPreviewUIState.reduce(intent: FlowPreviewIntent) = when (intent) {
        FlowPreviewIntent.LoadColorSchemes -> this
        FlowPreviewIntent.LoadTopBars -> this
        is FlowPreviewIntent.ColorSchemesLoaded -> copy(
            review = review.copy(colorScheme = intent.review),
            billingInfo = billingInfo.copy(colorScheme = intent.billingInfo),
            creditCard = creditCard.copy(colorScheme = intent.creditCard),
            address = address.copy(colorScheme = intent.address),
        )
        is FlowPreviewIntent.TopBarsLoaded -> copy(
            review = review.copy(topAppBar = intent.review),
            billingInfo = billingInfo.copy(topAppBar = intent.billingInfo),
            creditCard = creditCard.copy(topAppBar = intent.creditCard),
            address = address.copy(topAppBar = intent.address),
        )
    }

    override fun sideEffect(state: FlowPreviewUIState, intent: FlowPreviewIntent) = when (intent) {
        FlowPreviewIntent.LoadColorSchemes -> observeColorSchemes(colorSchemeRepository)
        FlowPreviewIntent.LoadTopBars -> observeTopAppBar(topAppBarRepository)
        is FlowPreviewIntent.ColorSchemesLoaded -> null
        is FlowPreviewIntent.TopBarsLoaded -> null
    }
}
