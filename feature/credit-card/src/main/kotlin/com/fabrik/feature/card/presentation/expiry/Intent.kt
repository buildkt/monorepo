package com.fabrik.feature.card.expiry

import com.fabrik.feature.card.domain.ExpiryCodeError

sealed interface ExpiryIntent {

    data class ExpiryChanged(val expiry: String) : ExpiryIntent

    data class ExpiryValidated(val error: ExpiryCodeError?): ExpiryIntent

    object ExpiryExitWithoutSave : ExpiryIntent

    object ExpiryCompleted : ExpiryIntent
}
