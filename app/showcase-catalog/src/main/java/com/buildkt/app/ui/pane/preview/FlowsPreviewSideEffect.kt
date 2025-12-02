package com.buildkt.app.ui.pane.preview

import com.buildkt.app.data.ColorSchemeRepository
import com.buildkt.app.data.TopAppBarRepository
import com.buildkt.app.ui.pane.preview.FlowPreviewIntent.ColorSchemesLoaded
import com.buildkt.app.ui.pane.preview.FlowPreviewIntent.TopBarsLoaded
import com.buildkt.mvi.observableSideEffect
import kotlinx.coroutines.flow.combine

fun observeColorSchemes(repository: ColorSchemeRepository) = observableSideEffect<FlowPreviewUIState, FlowPreviewIntent> { state ->
    combine(
        flow = repository.colorScheme(appId = state.review.appId),
        flow2 = repository.colorScheme(appId = state.billingInfo.appId),
        flow3 = repository.colorScheme(appId = state.creditCard.appId),
        flow4 = repository.colorScheme(appId = state.address.appId)
    ) { review, billingInfo, creditCard, address ->
        ColorSchemesLoaded(review, billingInfo, creditCard, address)
    }
}

fun observeTopAppBar(repository: TopAppBarRepository) = observableSideEffect<FlowPreviewUIState, FlowPreviewIntent> { state ->
    combine(
        flow = repository.topAppBar(appId = state.review.appId),
        flow2 = repository.topAppBar(appId = state.billingInfo.appId),
        flow3 = repository.topAppBar(appId = state.creditCard.appId),
        flow4 = repository.topAppBar(appId = state.address.appId)
    ) { review, billingInfo, creditCard, address ->
        TopBarsLoaded(review, billingInfo, creditCard, address)
    }
}
