package com.buildkt.feature.card.presentation.number

import com.buildkt.feature.card.domain.CardNumberError
import com.buildkt.feature.card.domain.CardType
import com.buildkt.mvi.TriggersSideEffect

sealed interface CardNumberIntent {
    @TriggersSideEffect
    data class CardNumberChanged(val newNumber: String) : CardNumberIntent

    @TriggersSideEffect
    data class DetectedCardType(val cardType: CardType) : CardNumberIntent

    @TriggersSideEffect
    data class CardNumberValidated(val error: CardNumberError?) : CardNumberIntent

    @TriggersSideEffect
    object CardNumberExitWithoutSave : CardNumberIntent

    @TriggersSideEffect
    object CardNumberCompleted : CardNumberIntent
}
