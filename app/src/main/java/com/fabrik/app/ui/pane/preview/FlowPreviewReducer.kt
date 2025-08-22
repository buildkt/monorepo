package com.fabrik.app.ui.pane.preview

import com.fabrik.app.data.ColorSchemeRepository
import com.fabrik.mvi.Reducer
import com.fabrik.mvi.toReducerResult

fun flowPreviewReducer(
    colorSchemeRepository: ColorSchemeRepository,
) = Reducer<FlowPreviewUIState, FlowPreviewIntent> { state, intent ->
    when (intent) {
        FlowPreviewIntent.LoadColorSchemes -> state
            .toReducerResult(sideEffect = observeColorSchemes(colorSchemeRepository))

        is FlowPreviewIntent.ColorSchemesLoaded -> state
            .copy(
                review = state.review.copy(colorScheme = intent.review),
                billingInfo = state.billingInfo.copy(colorScheme = intent.billingInfo),
                creditCard = state.creditCard.copy(colorScheme = intent.creditCard),
                address = state.address.copy(colorScheme = intent.address),
            )
            .toReducerResult()
    }
}
