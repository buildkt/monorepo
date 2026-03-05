package com.buildkt.supermarket.feature.checkout.payment

import com.buildkt.mvi.Reducer
import com.buildkt.supermarket.domain.CardType

val PaymentReducer: Reducer<PaymentUiState, PaymentIntent> = Reducer { state, intent ->
    when (intent) {
        PaymentIntent.PaneLaunched -> state.copy(isLoading = true, error = null)

        PaymentIntent.BackClicked -> state

        is PaymentIntent.PaymentMethodSelected -> state.copy(
            selectedPaymentMethodId = intent.paymentMethodId,
            showCardForm = false,
        )

        PaymentIntent.ShowCardForm -> state.copy(showCardForm = true)

        PaymentIntent.HideCardForm -> state.copy(showCardForm = false)

        is PaymentIntent.CardNumberChanged -> {
            val cleaned = intent.value.filter { it.isDigit() }.take(16)
            val cardType = detectCardType(cleaned)
            state.copy(
                cardNumber = cleaned,
                cardNumberError = validateCardNumber(cleaned),
                detectedCardType = cardType,
            )
        }

        is PaymentIntent.CardholderNameChanged -> state.copy(
            cardholderName = intent.value,
            cardholderNameError = if (intent.value.isBlank()) "Name is required" else null,
        )

        is PaymentIntent.ExpiryDateChanged -> {
            val cleaned = intent.value.filter { it.isDigit() }.take(4)
            val formatted = when {
                cleaned.length <= 2 -> cleaned
                else -> "${cleaned.take(2)}/${cleaned.drop(2)}"
            }
            state.copy(
                expiryDate = formatted,
                expiryDateError = validateExpiryDate(formatted),
            )
        }

        is PaymentIntent.CvvChanged -> {
            val cleaned = intent.value.filter { it.isDigit() }.take(4)
            state.copy(
                cvv = cleaned,
                cvvError = if (cleaned.length < 3) "CVV must be 3-4 digits" else null,
            )
        }

        is PaymentIntent.SaveCardChanged -> state.copy(saveCard = intent.save)

        is PaymentIntent.CardTypeDetected -> state.copy(detectedCardType = intent.cardType)

        PaymentIntent.ContinueClicked -> state.copy(isLoading = true)

        is PaymentIntent.LoadResult.Success -> state.copy(
            isLoading = false,
            savedPaymentMethods = intent.paymentMethods,
            selectedPaymentMethodId = intent.defaultPaymentMethodId,
            error = null,
        )

        is PaymentIntent.LoadResult.Failure -> state.copy(
            isLoading = false,
            error = intent.message,
        )

        is PaymentIntent.SaveCardResult.Success -> state.copy(
            isLoading = false,
            selectedPaymentMethodId = intent.paymentMethodId,
            showCardForm = false,
        )

        is PaymentIntent.SaveCardResult.Failure -> state.copy(
            isLoading = false,
            error = intent.message,
        )
    }
}

private fun detectCardType(cardNumber: String): CardType? {
    return when {
        cardNumber.startsWith("4") -> CardType.VISA
        cardNumber.startsWith("5") || cardNumber.startsWith("2") -> CardType.MASTERCARD
        cardNumber.startsWith("34") || cardNumber.startsWith("37") -> CardType.AMEX
        cardNumber.startsWith("6") -> CardType.DISCOVER
        else -> null
    }
}

private fun validateCardNumber(cardNumber: String): String? {
    return when {
        cardNumber.length < 15 -> "Card number must be at least 15 digits"
        !isValidLuhn(cardNumber) -> "Invalid card number"
        else -> null
    }
}

private fun isValidLuhn(number: String): Boolean {
    if (number.length < 13) return false
    var sum = 0
    var alternate = false
    for (i in number.length - 1 downTo 0) {
        var n = number[i].digitToInt()
        if (alternate) {
            n *= 2
            if (n > 9) n -= 9
        }
        sum += n
        alternate = !alternate
    }
    return sum % 10 == 0
}

private fun validateExpiryDate(expiryDate: String): String? {
    if (expiryDate.length < 5) return "Enter expiry date"
    val parts = expiryDate.split("/")
    if (parts.size != 2) return "Invalid format"
    val month = parts[0].toIntOrNull() ?: return "Invalid month"
    val year = parts[1].toIntOrNull() ?: return "Invalid year"
    if (month < 1 || month > 12) return "Invalid month"
    val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) % 100
    val currentMonth = java.util.Calendar.getInstance().get(java.util.Calendar.MONTH) + 1
    if (year < currentYear || (year == currentYear && month < currentMonth)) {
        return "Card expired"
    }
    return null
}
