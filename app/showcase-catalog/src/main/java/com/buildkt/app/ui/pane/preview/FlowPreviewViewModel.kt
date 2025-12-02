package com.buildkt.app.ui.pane.preview

import androidx.lifecycle.SavedStateHandle
import com.buildkt.feature.address.AddressRoute
import com.buildkt.form.billinginfo.BillingInfoRoute
import com.buildkt.form.card.ui.pane.CardFormRoute.Companion.CreditCardGraph
import com.buildkt.flow.account.AccountRoute
import com.buildkt.form.review.ReviewRoute
import com.buildkt.mvi.Reducer
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class FlowPreviewViewModel @Inject constructor(
    reducer: Reducer<FlowPreviewUIState, FlowPreviewIntent>,
    savedStateHandle: SavedStateHandle,
) : ViewModel<FlowPreviewUIState, FlowPreviewIntent>(
    initialState = FlowPreviewUIState(
        review = PreviewUiState(appId = ReviewRoute),
        creditCard = PreviewUiState(appId = CreditCardGraph),
        billingInfo = PreviewUiState(appId = BillingInfoRoute),
        address = PreviewUiState(appId = AddressRoute),
        account = PreviewUiState(appId = AccountRoute),
    ),
    reducer = reducer,
) {

    init {
        onIntent(FlowPreviewIntent.LoadColorSchemes)
        onIntent(FlowPreviewIntent.LoadTopBars)
    }
}
