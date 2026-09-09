package com.buildkt.supermarket.feature.checkout.payment

import androidx.compose.runtime.Immutable
import com.buildkt.supermarket.domain.CardType
import com.buildkt.supermarket.domain.PaymentMethod

@Immutable
data class PaymentUiState(
    val isLoading: Boolean = true,
    val savedPaymentMethods: List<PaymentMethodUiModel> = emptyList(),
    val selectedPaymentMethodId: String? = null,
    val showCardForm: Boolean = false,
    val cardNumber: String = "",
    val cardNumberError: String? = null,
    val cardholderName: String = "",
    val cardholderNameError: String? = null,
    val expiryDate: String = "",
    val expiryDateError: String? = null,
    val cvv: String = "",
    val cvvError: String? = null,
    val saveCard: Boolean = false,
    val detectedCardType: CardType? = null,
    val error: String? = null,
) {
    val isFormValid: Boolean
        get() = if (showCardForm) {
            cardNumber.length >= 15 &&
                cardNumberError == null &&
                cardholderName.isNotBlank() &&
                cardholderNameError == null &&
                expiryDate.length == 5 &&
                expiryDateError == null &&
                cvv.length >= 3 &&
                cvvError == null
        } else {
            selectedPaymentMethodId != null
        }

    val canContinue: Boolean
        get() = (selectedPaymentMethodId != null || isFormValid) && !isLoading
}

@Immutable
data class PaymentMethodUiModel(
    val id: String,
    val cardType: CardType,
    val maskedNumber: String,
    val cardholderName: String,
    val expiryDisplay: String,
    val isDefault: Boolean,
    val paymentMethod: PaymentMethod,
)
