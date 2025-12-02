package com.buildkt.feature.card.expiry

import com.buildkt.feature.card.domain.ExpiryCodeError
import com.buildkt.mvi.WithSideEffect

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
