package com.buildkt.feature.card.presentation.review

import com.buildkt.mvi.TriggersSideEffect

sealed interface CardReviewIntent {
    @TriggersSideEffect
    object ExitWithoutSaving : CardReviewIntent

    @TriggersSideEffect
    object Exit : CardReviewIntent
}
