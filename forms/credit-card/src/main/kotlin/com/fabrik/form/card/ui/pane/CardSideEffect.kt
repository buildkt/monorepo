package com.fabrik.form.card.ui.pane

sealed interface CardSideEffect {

    object ValidateCardNumber: CardSideEffect
    object CardNumberChanged: CardSideEffect
    object DetectCardType: CardSideEffect

    object ExpiryChanged: CardSideEffect
    object ValidateExpiryChanged: CardSideEffect

    object SecurityCodeChanged: CardSideEffect
    object ValidateSecurityCode: CardSideEffect
}