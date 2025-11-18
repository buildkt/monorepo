package com.fabrik.feature.card.number

import com.fabrik.config.GenerateConfigurationDsl
import com.fabrik.mvi.NoOpSideEffect
import com.fabrik.mvi.SideEffect

@GenerateConfigurationDsl
data class CardNumberConfiguration(
    val route: String,
    val sideEffects: CardNumberSideEffects
)

data class CardNumberSideEffects(
    val validateNumberSideEffect: SideEffect<CardNumberUiState, CardNumberIntent> = ValidateCardNumber(),
    val detectCardTypeSideEffect: SideEffect<CardNumberUiState, CardNumberIntent> = NoOpSideEffect(),
    val exitPaneSideEffect: SideEffect<CardNumberUiState, CardNumberIntent> = NoOpSideEffect(),
    val exitPaneWithoutSavingSideEffect: SideEffect<CardNumberUiState, CardNumberIntent> = NoOpSideEffect(),
)
