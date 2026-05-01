package com.buildkt.feature.card.presentation.expiry

import com.buildkt.feature.card.domain.ExpiryCodeError
import com.buildkt.feature.card.presentation.InputFieldValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CardExpiryReducerTest {

    @Test
    fun `ExpiryChanged updates value and clears error`() {
        val initial = ExpiryUiState(input = InputFieldValue(value = "", error = ExpiryCodeError.Empty))

        val next = cardExpiryReducer.reduce(initial, ExpiryIntent.ExpiryChanged("12/30"))

        assertEquals("12/30", next.input.value)
        assertNull(next.input.error)
    }

    @Test
    fun `ExpiryValidated sets error`() {
        val initial = ExpiryUiState()

        val next = cardExpiryReducer.reduce(initial, ExpiryIntent.ExpiryValidated(ExpiryCodeError.Expired))

        assertEquals(ExpiryCodeError.Expired, next.input.error)
    }

    @Test
    fun `ExpiryCompleted and ExpiryExitWithoutSave do not change state`() {
        val initial = ExpiryUiState(input = InputFieldValue(value = "01/99"))

        assertEquals(initial, cardExpiryReducer.reduce(initial, ExpiryIntent.ExpiryCompleted))
        assertEquals(initial, cardExpiryReducer.reduce(initial, ExpiryIntent.ExpiryExitWithoutSave))
    }
}
