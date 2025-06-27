package com.fabrik.form.card.ui.pane

import com.fabrik.form.card.model.CardType
import com.fabrik.form.card.model.validation.CardNumberValidator
import com.fabrik.form.card.model.validation.ExpiryDateValidator
import com.fabrik.form.card.model.validation.SecurityCodeValidator
import com.fabrik.mvi.Middleware

fun CardNumberChangedMiddleware(
) = Middleware<CardFormState, CardFormIntent, CardFormIntent.CardNumberChanged> { intent ->
    dispatch(intent = CardFormIntent.ValidateCardNumber(number = intent.newNumber))
    dispatch(intent = CardFormIntent.DetectCardType(number = intent.newNumber))
}

fun DetectCardTypeMiddleware() = Middleware<CardFormState, CardFormIntent, CardFormIntent.DetectCardType> { intent ->
    val digits = intent.number.filter { it.isDigit() }
    val cardType = CardType.entries.firstOrNull { it.pattern.matches(digits) } ?: CardType.Unknown

    dispatch(intent = CardFormIntent.DetectedCardType(cardType))
}

fun ValidateCardNumberMiddleware(
    cardNumberValidator: CardNumberValidator
) = Middleware<CardFormState, CardFormIntent, CardFormIntent.ValidateCardNumber> { intent ->
    val error = cardNumberValidator.validate(number = intent.number)

    dispatch(intent = CardFormIntent.CardNumberValidated(error))
}

fun ExpiryDateChangedMiddleware(
) = Middleware<CardFormState, CardFormIntent, CardFormIntent.ExpiryDateChanged> { intent ->
    dispatch(intent = CardFormIntent.ValidateExpiryDate(expiry = intent.newExpiry))
}

fun ValidateExpiryDateMiddleware(
    expiryDateValidator: ExpiryDateValidator
) = Middleware<CardFormState, CardFormIntent, CardFormIntent.ValidateExpiryDate> { intent ->
    val error = expiryDateValidator.validate(expiry = intent.expiry)

    dispatch(intent = CardFormIntent.ExpiryDateValidated(error))
}

fun CardSecurityCodeChangedMiddleware(
) = Middleware<CardFormState, CardFormIntent, CardFormIntent.CardSecurityCodeChanged> { intent ->
    dispatch(intent = CardFormIntent.ValidateCardSecurityCode(code = intent.newCode, expectedLength = 3))
}

fun ValidateCardSecurityCodeMiddleware(
    securityCodeValidator: SecurityCodeValidator
) = Middleware<CardFormState, CardFormIntent, CardFormIntent.ValidateCardSecurityCode> { intent ->
    val error = securityCodeValidator.validate(code = intent.code, expectedLength = intent.expectedLength)

    dispatch(intent = CardFormIntent.CardSecurityCodeValidated(error))
}