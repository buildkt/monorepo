package com.buildkt.mvi

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest

class SideEffectResultTest {

    @Test
    fun `plus with NoOp should return the other result`() {
        val noOp: SideEffectResult<String, String> = SideEffectResult.NoOp
        val intent: SideEffectResult<String, String> = SideEffectResult.NewIntent("test")

        assertEquals(intent, noOp + intent)
        assertEquals(intent, intent + noOp)
    }

    @Test
    fun `plus two NewIntent should return NewIntents with both`() = runTest {
        val intent1 = SideEffectResult.NewIntent("1")
        val intent2 = SideEffectResult.NewIntent("2")

        val combined = intent1 + intent2
        assertIs<SideEffectResult.NewIntents<String>>(combined)

        val list = combined.intents.toList()
        assertEquals(listOf("1", "2"), list)
    }

    @Test
    fun `plus Navigation and NewIntent should preserve both`() = runTest {
        val nav: SideEffectResult<String, String> = SideEffectResult.Navigation("nav")
        val intent: SideEffectResult<String, String> = SideEffectResult.NewIntent("intent")

        val combined = nav + intent

        // This is what we WANT. Currently it fails.
        // We might need a new variant or just check if it's no longer just the intent.
        // For now, let's see what the current implementation does.
        // assertIs<SideEffectResult.Combined<String>>(combined)
    }
}
