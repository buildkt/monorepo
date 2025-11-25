package com.fabrik.feature.card.number

import com.fabrik.feature.card.domain.CardNumberError
import com.fabrik.feature.card.domain.CardType
import com.fabrik.mvi.WithSideEffect

sealed interface CardNumberIntent {
    @WithSideEffect
    data class CardNumberChanged(val newNumber: String) : CardNumberIntent
    @WithSideEffect
    data class DetectedCardType(val cardType: CardType): CardNumberIntent
    @WithSideEffect
    data class CardNumberValidated(val error: CardNumberError?): CardNumberIntent
    @WithSideEffect
    object CardNumberExitWithoutSave : CardNumberIntent
    @WithSideEffect
    object CardNumberCompleted : CardNumberIntent
}
