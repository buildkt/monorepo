package com.fabrik.form.card.ui.pane

import com.fabrik.form.card.model.CardType
import com.fabrik.form.card.model.validation.CardNumberValidator
import com.fabrik.form.card.model.validation.ExpiryDateValidator
import com.fabrik.form.card.model.validation.SecurityCodeValidator
import com.fabrik.mvi.SideEffect

val DetectCardType = SideEffect<CardFormState, CardFormIntent> { state: CardFormState ->
    val digits = state.cardNumber.value.filter { it.isDigit() }
    val cardType = CardType.entries.firstOrNull { it.pattern.matches(digits) } ?: CardType.Unknown

    CardFormIntent.DetectedCardType(cardType)
}

fun ValidateCardNumber(
    cardNumberValidator: CardNumberValidator = CardNumberValidator(),
) = SideEffect<CardFormState, CardFormIntent> { state: CardFormState ->
    val error = cardNumberValidator.validate(number = state.cardNumber.value)

    CardFormIntent.CardNumberValidated(error)
}

fun ValidateExpiryChanged(
    expiryDateValidator: ExpiryDateValidator = ExpiryDateValidator(),
) = SideEffect<CardFormState, CardFormIntent> { state: CardFormState ->
    val error = expiryDateValidator.validate(expiry = state.cardExpiry.value)

    CardFormIntent.ExpiryDateValidated(error)
}

fun ValidateSecurityCode(
    securityCodeValidator: SecurityCodeValidator = SecurityCodeValidator(),
) = SideEffect<CardFormState, CardFormIntent> { state: CardFormState ->
    val error = securityCodeValidator.validate(code = state.cardSecurityCode.value, expectedLength = 3)

    CardFormIntent.CardSecurityCodeValidated(error)
}
