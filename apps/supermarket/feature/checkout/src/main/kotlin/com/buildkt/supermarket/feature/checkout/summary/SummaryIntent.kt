package com.buildkt.supermarket.feature.checkout.summary

import com.buildkt.mvi.TriggersSideEffect
import com.buildkt.supermarket.domain.DeliveryMethod

sealed interface SummaryIntent {

    @TriggersSideEffect
    data object PaneLaunched : SummaryIntent

    @TriggersSideEffect
    data object BackClicked : SummaryIntent

    @TriggersSideEffect
    data object EditShippingClicked : SummaryIntent

    @TriggersSideEffect
    data object EditPaymentClicked : SummaryIntent

    data class PromoCodeChanged(val code: String) : SummaryIntent

    @TriggersSideEffect
    data object ApplyPromoCode : SummaryIntent

    data class TermsAcceptedChanged(val accepted: Boolean) : SummaryIntent

    @TriggersSideEffect
    data object PlaceOrderClicked : SummaryIntent

    data class LoadResult(
        val shippingAddress: AddressSummary?,
        val deliveryMethod: DeliveryMethod,
        val paymentMethod: PaymentSummary?,
        val items: List<OrderItemSummary>,
        val subtotal: String,
        val shipping: String,
        val tax: String,
        val total: String,
    ) : SummaryIntent

    sealed interface PromoResult : SummaryIntent {
        data class Success(val discount: String, val newTotal: String) : PromoResult
        data class Failure(val message: String) : PromoResult
    }

    sealed interface PlaceOrderResult : SummaryIntent {
        @TriggersSideEffect
        data class Success(val orderId: String) : PlaceOrderResult

        data class Failure(val message: String) : PlaceOrderResult
    }
}
