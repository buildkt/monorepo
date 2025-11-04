package com.fabrik.form.card.ui.pane

import com.fabrik.mvi.Reducer

class CardFormStateReducer: Reducer<CardFormState, CardFormIntent>() {

    override fun CardFormState.reduce(intent: CardFormIntent) = when (intent) {
        is CardFormIntent.CardNumberChanged -> copy(cardNumber = cardNumber.copy(value = intent.newNumber, error = null))
        is CardFormIntent.DetectedCardType -> copy(cardType = intent.cardType)
        is CardFormIntent.CardNumberValidated -> copy(cardNumber = cardNumber.copy(error = intent.error))
        is CardFormIntent.ExpiryDateChanged -> copy(cardExpiry = cardExpiry.copy(value = intent.newExpiry, error = null))
        is CardFormIntent.ExpiryDateValidated -> copy(cardExpiry = cardExpiry.copy(error = intent.error))
        is CardFormIntent.CardSecurityCodeChanged -> copy(cardSecurityCode = cardSecurityCode.copy(value = intent.newCode, error = null))
        is CardFormIntent.CardSecurityCodeValidated -> copy(cardSecurityCode = cardSecurityCode.copy(error = intent.error))
        is CardFormIntent.ResetForm -> CardFormState()
    }

    override fun sideEffect(state: CardFormState, intent: CardFormIntent) = when (intent) {
        is CardFormIntent.CardNumberChanged -> ValidateCardNumber()
        is CardFormIntent.DetectedCardType -> null
        is CardFormIntent.CardNumberValidated -> DetectCardType
        is CardFormIntent.ExpiryDateChanged -> null
        is CardFormIntent.ExpiryDateValidated -> ValidateExpiryChanged()
        is CardFormIntent.CardSecurityCodeChanged -> ValidateSecurityCode()
        is CardFormIntent.CardSecurityCodeValidated -> null
        is CardFormIntent.ResetForm -> null
    }
}