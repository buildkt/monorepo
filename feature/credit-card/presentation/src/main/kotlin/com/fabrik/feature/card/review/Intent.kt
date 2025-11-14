package com.fabrik.feature.card.review

sealed interface CardReviewIntent {

    object ExitWithoutSaving : CardReviewIntent

    object Exit : CardReviewIntent
}
