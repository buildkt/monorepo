package com.fabrik.feature.card.number

import com.fabrik.feature.card.CardNumberError
import com.fabrik.feature.card.CardType

sealed interface CardNumberIntent {

    data class CardNumberChanged(val newNumber: String) : CardNumberIntent

    data class DetectedCardType(val cardType: CardType): CardNumberIntent

    data class CardNumberValidated(val error: CardNumberError?): CardNumberIntent

    object CardNumberExitWithoutSave : CardNumberIntent

    object CardNumberCompleted : CardNumberIntent
}
