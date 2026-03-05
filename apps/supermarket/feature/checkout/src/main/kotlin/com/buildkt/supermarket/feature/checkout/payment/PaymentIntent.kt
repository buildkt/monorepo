package com.buildkt.supermarket.feature.checkout.payment

import com.buildkt.mvi.TriggersSideEffect
import com.buildkt.supermarket.domain.CardType

sealed interface PaymentIntent {

    @TriggersSideEffect
    data object PaneLaunched : PaymentIntent

    @TriggersSideEffect
    data object BackClicked : PaymentIntent

    data class PaymentMethodSelected(val paymentMethodId: String) : PaymentIntent

    data object ShowCardForm : PaymentIntent

    data object HideCardForm : PaymentIntent

    data class CardNumberChanged(val value: String) : PaymentIntent

    data class CardholderNameChanged(val value: String) : PaymentIntent

    data class ExpiryDateChanged(val value: String) : PaymentIntent

    data class CvvChanged(val value: String) : PaymentIntent

    data class SaveCardChanged(val save: Boolean) : PaymentIntent

    data class CardTypeDetected(val cardType: CardType?) : PaymentIntent

    @TriggersSideEffect
    data object ContinueClicked : PaymentIntent

    sealed interface LoadResult : PaymentIntent {
        data class Success(
            val paymentMethods: List<PaymentMethodUiModel>,
            val defaultPaymentMethodId: String?,
        ) : LoadResult

        data class Failure(val message: String) : LoadResult
    }

    sealed interface SaveCardResult : PaymentIntent {
        data class Success(val paymentMethodId: String) : SaveCardResult
        data class Failure(val message: String) : SaveCardResult
    }
}
