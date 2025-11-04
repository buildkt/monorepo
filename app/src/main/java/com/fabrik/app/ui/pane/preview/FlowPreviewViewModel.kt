package com.fabrik.app.ui.pane.preview

import androidx.lifecycle.SavedStateHandle
import com.fabrik.feature.address.AddressRoute
import com.fabrik.form.billinginfo.BillingInfoRoute
import com.fabrik.form.card.ui.pane.CardFormRoute.Companion.CreditCardGraph
import com.fabrik.flow.account.AccountRoute
import com.fabrik.form.review.ReviewRoute
import com.fabrik.mvi.Reducer
import com.fabrik.mvi.ViewModel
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
