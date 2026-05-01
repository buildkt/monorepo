package com.buildkt.feature.card.presentation.cvv

import com.buildkt.feature.card.domain.CvvError
import com.buildkt.feature.card.presentation.InputFieldValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CardCvvReducerTest {

    @Test
    fun `CvvChanged updates value and clears error`() {
        val initial = CvvUiState(input = InputFieldValue(value = "", error = CvvError.Empty))

        val next = cardCvvReducer.reduce(initial, CvvIntent.CvvChanged("123"))

        assertEquals("123", next.input.value)
        assertNull(next.input.error)
    }

    @Test
    fun `CvvValidated sets error`() {
        val initial = CvvUiState()

        val next = cardCvvReducer.reduce(initial, CvvIntent.CvvValidated(CvvError.InvalidLength))

        assertEquals(CvvError.InvalidLength, next.input.error)
    }

    @Test
    fun `CvvCompleted and CvvExitWithoutSave do not change state`() {
        val initial = CvvUiState(input = InputFieldValue(value = "12"))

        assertEquals(initial, cardCvvReducer.reduce(initial, CvvIntent.CvvCompleted))
        assertEquals(initial, cardCvvReducer.reduce(initial, CvvIntent.CvvExitWithoutSave))
    }
}
