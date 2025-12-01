package com.fabrik.feature.card.expiry

import com.fabrik.feature.card.domain.ExpiryCodeError
import com.fabrik.mvi.WithSideEffect

sealed interface ExpiryIntent {
    @WithSideEffect
    data class ExpiryChanged(val expiry: String) : ExpiryIntent
    @WithSideEffect
    data class ExpiryValidated(val error: ExpiryCodeError?): ExpiryIntent
    @WithSideEffect
    object ExpiryExitWithoutSave : ExpiryIntent
    @WithSideEffect
    object ExpiryCompleted : ExpiryIntent
}
