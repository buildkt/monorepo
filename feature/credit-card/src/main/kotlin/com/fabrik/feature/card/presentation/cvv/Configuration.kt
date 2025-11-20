package com.fabrik.feature.card.cvv

import com.fabrik.config.GenerateConfigurationDsl
import com.fabrik.mvi.noOpSideEffect
import com.fabrik.mvi.SideEffect

@GenerateConfigurationDsl
data class CardCvvConfiguration(
    val route: String,
    val sideEffects: CardCvvSideEffects
)

data class CardCvvSideEffects(
    val validateCvvSideEffect: SideEffect<CvvUiState, CvvIntent> = ValidateCvv(),
    val exitPaneSideEffect: SideEffect<CvvUiState, CvvIntent> = noOpSideEffect(),
    val exitPaneWithoutSavingSideEffect: SideEffect<CvvUiState, CvvIntent> = noOpSideEffect(),
)
