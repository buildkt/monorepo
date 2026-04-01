package com.buildkt.feature.card.presentation.expiry

import com.buildkt.feature.card.domain.ExpiryCodeError
import com.buildkt.mvi.TriggersSideEffect

sealed interface ExpiryIntent {
    @TriggersSideEffect
    data class ExpiryChanged(val expiry: String) : ExpiryIntent

    @TriggersSideEffect
    data class ExpiryValidated(val error: ExpiryCodeError?) : ExpiryIntent

    @TriggersSideEffect
    object ExpiryExitWithoutSave : ExpiryIntent

    @TriggersSideEffect
    object ExpiryCompleted : ExpiryIntent
}
