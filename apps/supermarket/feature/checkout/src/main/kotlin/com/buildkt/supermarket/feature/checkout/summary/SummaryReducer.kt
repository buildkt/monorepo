package com.buildkt.supermarket.feature.checkout.summary

import com.buildkt.mvi.Reducer

val SummaryReducer: Reducer<SummaryUiState, SummaryIntent> = Reducer { state, intent ->
    when (intent) {
        SummaryIntent.PaneLaunched -> state.copy(isLoading = true, error = null)

        SummaryIntent.BackClicked,
        SummaryIntent.EditShippingClicked,
        SummaryIntent.EditPaymentClicked -> state

        is SummaryIntent.PromoCodeChanged -> state.copy(
            promoCode = intent.code,
            promoCodeError = null,
        )

        SummaryIntent.ApplyPromoCode -> state.copy(isLoading = true)

        is SummaryIntent.TermsAcceptedChanged -> state.copy(termsAccepted = intent.accepted)

        SummaryIntent.PlaceOrderClicked -> state.copy(isLoading = true)

        is SummaryIntent.LoadResult -> state.copy(
            isLoading = false,
            shippingAddress = intent.shippingAddress,
            deliveryMethod = intent.deliveryMethod,
            paymentMethod = intent.paymentMethod,
            items = intent.items,
            subtotal = intent.subtotal,
            shipping = intent.shipping,
            tax = intent.tax,
            total = intent.total,
            error = null,
        )

        is SummaryIntent.PromoResult.Success -> state.copy(
            isLoading = false,
            discount = intent.discount,
            total = intent.newTotal,
            promoApplied = true,
            promoCodeError = null,
        )

        is SummaryIntent.PromoResult.Failure -> state.copy(
            isLoading = false,
            promoCodeError = intent.message,
        )

        is SummaryIntent.PlaceOrderResult.Success -> state.copy(isLoading = false)

        is SummaryIntent.PlaceOrderResult.Failure -> state.copy(
            isLoading = false,
            error = intent.message,
        )
    }
}
