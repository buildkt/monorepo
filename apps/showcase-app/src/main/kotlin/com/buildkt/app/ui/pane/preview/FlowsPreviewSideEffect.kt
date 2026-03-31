package com.buildkt.app.ui.pane.preview

import com.buildkt.app.data.ColorSchemeRepository
import com.buildkt.app.ui.pane.preview.FlowPreviewIntent.ColorSchemesLoaded
import com.buildkt.mvi.observableSideEffect
import kotlinx.coroutines.flow.combine

fun observeColorSchemes(repository: ColorSchemeRepository) =
    observableSideEffect<FlowPreviewUIState, FlowPreviewIntent> { state ->
        combine(
            flow = repository.colorScheme(appId = state.review.flowRoute),
            flow2 = repository.colorScheme(appId = state.product.flowRoute),
            flow3 = repository.colorScheme(appId = state.creditCard.flowRoute),
        ) { review, billingInfo, creditCard ->
            ColorSchemesLoaded(review, billingInfo, creditCard)
        }
    }
