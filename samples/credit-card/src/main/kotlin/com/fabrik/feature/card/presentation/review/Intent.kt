package com.fabrik.feature.card.review

import com.fabrik.mvi.WithSideEffect

sealed interface CardReviewIntent {
    @WithSideEffect
    object ExitWithoutSaving : CardReviewIntent
    @WithSideEffect
    object Exit : CardReviewIntent
}
