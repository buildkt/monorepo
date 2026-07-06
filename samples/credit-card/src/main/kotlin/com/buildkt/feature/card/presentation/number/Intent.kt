package com.buildkt.feature.card.presentation.number

import com.buildkt.feature.card.domain.CardNumberError
import com.buildkt.feature.card.domain.CardType
sealed interface CardNumberIntent {
    data class CardNumberChanged(val newNumber: String) : CardNumberIntent
    data class DetectedCardType(val cardType: CardType) : CardNumberIntent
    data class CardNumberValidated(val error: CardNumberError?) : CardNumberIntent
    object CardNumberExitWithoutSave : CardNumberIntent
    object CardNumberCompleted : CardNumberIntent
}
