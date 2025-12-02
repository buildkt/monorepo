package com.buildkt.feature.card.review

import com.buildkt.mvi.TriggersSideEffect

sealed interface CardReviewIntent {
    @TriggersSideEffect
    object ExitWithoutSaving : CardReviewIntent
    @TriggersSideEffect
    object Exit : CardReviewIntent
}
