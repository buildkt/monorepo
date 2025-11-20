package com.fabrik.feature.card.expiry

import com.fabrik.config.GenerateConfigurationDsl
import com.fabrik.mvi.noOpSideEffect
import com.fabrik.mvi.SideEffect

@GenerateConfigurationDsl
data class CardExpiryConfiguration(
    val route: String,
    val sideEffects: ExpirySideEffects
)

data class ExpirySideEffects(
    val validateExpirySideEffect: SideEffect<ExpiryUiState, ExpiryIntent> = ValidateExpiry(),
    val exitPaneSideEffect: SideEffect<ExpiryUiState, ExpiryIntent> = noOpSideEffect(),
    val exitPaneWithoutSavingSideEffect: SideEffect<ExpiryUiState, ExpiryIntent> = noOpSideEffect(),
)
