package com.fabrik.form.card.ui.pane

import com.fabrik.form.card.model.CardNumberError
import com.fabrik.form.card.model.CardType
import com.fabrik.form.card.model.ExpiryDateError
import com.fabrik.form.card.model.SecurityCodeError

sealed interface CardFormIntent {

    data class CardNumberChanged(val newNumber: String) : CardFormIntent

    data class DetectCardType(val number: String): CardFormIntent

    data class DetectedCardType(val cardType: CardType): CardFormIntent

    data class ValidateCardNumber(val number: String): CardFormIntent

    data class CardNumberValidated(val error: CardNumberError?): CardFormIntent

    data class ExpiryDateChanged(val newExpiry: String) : CardFormIntent

    data class ValidateExpiryDate(val expiry: String): CardFormIntent

    data class ExpiryDateValidated(val error: ExpiryDateError?): CardFormIntent

    data class CardSecurityCodeChanged(val newCode: String) : CardFormIntent

    data class ValidateCardSecurityCode(val code: String, val expectedLength: Int): CardFormIntent

    data class CardSecurityCodeValidated(val error: SecurityCodeError?): CardFormIntent

    object ResetForm : CardFormIntent
}