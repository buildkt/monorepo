package com.fabrik.feature.card.expiry

import com.fabrik.config.GenerateConfigurationDsl
import com.fabrik.mvi.NoOpSideEffect
import com.fabrik.mvi.SideEffect

@GenerateConfigurationDsl
data class CardExpiryConfiguration(
    val route: String,
    val sideEffects: ExpirySideEffects
)

data class ExpirySideEffects(
    val validateExpirySideEffect: SideEffect<ExpiryUiState, ExpiryIntent> = ValidateExpiry(),
    val exitPaneSideEffect: SideEffect<ExpiryUiState, ExpiryIntent> = NoOpSideEffect(),
    val exitPaneWithoutSavingSideEffect: SideEffect<ExpiryUiState, ExpiryIntent> = NoOpSideEffect(),
)
