package com.buildkt.feature.card.presentation.number

import com.buildkt.feature.card.domain.CardNumberError
import com.buildkt.feature.card.domain.CardType
import com.buildkt.feature.card.presentation.InputFieldValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CardNumberReducerTest {

    @Test
    fun `CardNumberChanged updates value and clears error`() {
        val initial = CardNumberUiState(input = InputFieldValue(value = "", error = CardNumberError.Empty))

        val next = cardNumberReducer.reduce(
            initial,
            CardNumberIntent.CardNumberChanged("4111"),
        )

        assertEquals("4111", next.input.value)
        assertNull(next.input.error)
    }

    @Test
    fun `CardNumberValidated sets error on input`() {
        val initial = CardNumberUiState()

        val next = cardNumberReducer.reduce(
            initial,
            CardNumberIntent.CardNumberValidated(CardNumberError.InvalidLuhn),
        )

        assertEquals(CardNumberError.InvalidLuhn, next.input.error)
    }

    @Test
    fun `DetectedCardType does not change state`() {
        val initial = CardNumberUiState(input = InputFieldValue(value = "4"))

        val next = cardNumberReducer.reduce(initial, CardNumberIntent.DetectedCardType(CardType.Visa))

        assertEquals(initial, next)
    }

    @Test
    fun `exit and completed intents do not change state`() {
        val initial = CardNumberUiState()

        assertEquals(initial, cardNumberReducer.reduce(initial, CardNumberIntent.CardNumberExitWithoutSave))
        assertEquals(initial, cardNumberReducer.reduce(initial, CardNumberIntent.CardNumberCompleted))
    }
}
