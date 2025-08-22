package com.fabrik.form.card.ui.pane

import com.fabrik.form.card.model.CardType
import com.fabrik.form.card.model.validation.CardNumberValidator
import com.fabrik.form.card.model.validation.ExpiryDateValidator
import com.fabrik.form.card.model.validation.SecurityCodeValidator
import com.fabrik.mvi.SideEffectHandler

class CardSideEffectHandler(
    private val cardNumberValidator: CardNumberValidator,
    private val securityCodeValidator: SecurityCodeValidator,
    private val expiryDateValidator: ExpiryDateValidator,
): SideEffectHandler<CardFormState, CardFormIntent, CardSideEffect> {

    override suspend fun handle(
        state: CardFormState,
        effect: CardSideEffect,
        onNewIntent: (CardFormIntent) -> Unit
    ) {
        when (effect) {
            CardSideEffect.CardNumberChanged -> {
                onNewIntent(CardFormIntent.ValidateCardNumber(number = state.cardNumber.value))
                onNewIntent(CardFormIntent.DetectCardType(number = state.cardNumber.value))
            }
            CardSideEffect.DetectCardType -> {
                val digits = state.cardNumber.value.filter { it.isDigit() }
                val cardType = CardType.entries.firstOrNull { it.pattern.matches(digits) } ?: CardType.Unknown

                onNewIntent(CardFormIntent.DetectedCardType(cardType))
            }
            CardSideEffect.ValidateCardNumber -> {
                val error = cardNumberValidator.validate(number = state.cardNumber.value)

                onNewIntent(CardFormIntent.CardNumberValidated(error))
            }
            CardSideEffect.ExpiryChanged -> {
                onNewIntent(CardFormIntent.ValidateExpiryDate(expiry = state.cardExpiry.value))
            }
            CardSideEffect.ValidateExpiryChanged -> {
                val error = expiryDateValidator.validate(expiry = state.cardExpiry.value)

                onNewIntent(CardFormIntent.ExpiryDateValidated(error))
            }
            CardSideEffect.SecurityCodeChanged -> {
                onNewIntent(CardFormIntent.ValidateCardSecurityCode(code = state.cardSecurityCode.value, expectedLength = 3))
            }
            CardSideEffect.ValidateSecurityCode -> {
                val error = securityCodeValidator.validate(code = state.cardSecurityCode.value, expectedLength = 3)

                onNewIntent(CardFormIntent.CardSecurityCodeValidated(error))
            }
        }
    }
}