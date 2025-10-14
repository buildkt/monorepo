package com.fabrik.app.ui.pane.preview

import com.fabrik.app.data.ColorSchemeRepository
import com.fabrik.app.data.TopAppBarRepository
import com.fabrik.app.ui.pane.preview.FlowPreviewIntent.ColorSchemesLoaded
import com.fabrik.app.ui.pane.preview.FlowPreviewIntent.TopBarsLoaded
import com.fabrik.mvi.ObservableSideEffect
import kotlinx.coroutines.flow.combine

fun observeColorSchemes(repository: ColorSchemeRepository) = ObservableSideEffect<FlowPreviewUIState, FlowPreviewIntent> { state ->
    combine(
        flow = repository.colorScheme(appId = state.review.appId),
        flow2 = repository.colorScheme(appId = state.billingInfo.appId),
        flow3 = repository.colorScheme(appId = state.creditCard.appId),
        flow4 = repository.colorScheme(appId = state.address.appId)
    ) { review, billingInfo, creditCard, address ->
        ColorSchemesLoaded(review, billingInfo, creditCard, address)
    }
}

fun observeTopAppBar(repository: TopAppBarRepository) = ObservableSideEffect<FlowPreviewUIState, FlowPreviewIntent> { state ->
    combine(
        flow = repository.topAppBar(appId = state.review.appId),
        flow2 = repository.topAppBar(appId = state.billingInfo.appId),
        flow3 = repository.topAppBar(appId = state.creditCard.appId),
        flow4 = repository.topAppBar(appId = state.address.appId)
    ) { review, billingInfo, creditCard, address ->
        TopBarsLoaded(review, billingInfo, creditCard, address)
    }
}
