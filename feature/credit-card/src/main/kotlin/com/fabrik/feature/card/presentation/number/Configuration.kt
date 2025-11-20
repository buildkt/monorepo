package com.fabrik.feature.card.number

import com.fabrik.config.GenerateConfigurationDsl
import com.fabrik.mvi.noOpSideEffect
import com.fabrik.mvi.SideEffect

@GenerateConfigurationDsl
data class CardNumberConfiguration(
    val route: String,
    val sideEffects: CardNumberSideEffects
)

data class CardNumberSideEffects(
    val validateNumberSideEffect: SideEffect<CardNumberUiState, CardNumberIntent> = ValidateCardNumber(),
    val detectCardTypeSideEffect: SideEffect<CardNumberUiState, CardNumberIntent> = noOpSideEffect(),
    val exitPaneSideEffect: SideEffect<CardNumberUiState, CardNumberIntent> = noOpSideEffect(),
    val exitPaneWithoutSavingSideEffect: SideEffect<CardNumberUiState, CardNumberIntent> = noOpSideEffect(),
)
