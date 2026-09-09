package com.buildkt.supermarket.feature.checkout.summary

import com.buildkt.supermarket.domain.DeliveryMethod

sealed interface SummaryIntent {
    data object PaneLaunched : SummaryIntent
    data object BackClicked : SummaryIntent
    data object EditShippingClicked : SummaryIntent
    data object EditPaymentClicked : SummaryIntent

    data class PromoCodeChanged(val code: String) : SummaryIntent
    data object ApplyPromoCode : SummaryIntent

    data class TermsAcceptedChanged(val accepted: Boolean) : SummaryIntent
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
        data class Success(val orderId: String) : PlaceOrderResult

        data class Failure(val message: String) : PlaceOrderResult
    }
}
