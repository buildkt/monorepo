package com.buildkt.feature.card.presentation.review

import kotlin.test.Test
import kotlin.test.assertEquals

class CardReviewReducerTest {

    @Test
    fun `ExitWithoutSaving does not change state`() {
        val initial = CardReviewUiState(cardNumber = "4111", expiryDate = "12/30", securityCode = "123")

        val next = cardReviewReducer.reduce(initial, CardReviewIntent.ExitWithoutSaving)

        assertEquals(initial, next)
    }

    @Test
    fun `Exit does not change state`() {
        val initial = CardReviewUiState()

        val next = cardReviewReducer.reduce(initial, CardReviewIntent.Exit)

        assertEquals(initial, next)
    }
}
