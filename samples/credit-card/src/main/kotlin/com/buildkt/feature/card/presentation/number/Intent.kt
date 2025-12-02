package com.buildkt.feature.card.number

import com.buildkt.feature.card.domain.CardNumberError
import com.buildkt.feature.card.domain.CardType
import com.buildkt.mvi.WithSideEffect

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
