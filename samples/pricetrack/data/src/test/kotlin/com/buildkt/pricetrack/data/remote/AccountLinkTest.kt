package com.buildkt.pricetrack.data.remote

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull

class AccountLinkTest {

    @Test
    fun `reads the release and debug links`() {
        val verify = assertIs<AccountLink.VerifyEmail>(AccountLink.parse("https://api.example.com/verify?token=a-B_1"))
        assertEquals("a-B_1", verify.token)
        assertFalse("a-B_1" in verify.toString())
        assertIs<AccountLink.ResetPassword>(AccountLink.parse("https://api.example.com/reset?token=abc"))
        assertIs<AccountLink.VerifyEmail>(AccountLink.parse("pricetrack-debug://verify?token=abc"))
        assertIs<AccountLink.ResetPassword>(AccountLink.parse("pricetrack-debug://reset?token=abc"))
    }

    @Test
    fun `ignores anything else`() {
        listOf(
            "https://api.example.com/verify",
            "https://api.example.com/verify?token=",
            "https://api.example.com/verify?token=a/b",
            "https://api.example.com/other?token=abc",
            "https://verify?token=abc",
            "pricetrack-debug://other?token=abc",
            "not a url",
            "",
        ).forEach { assertNull(AccountLink.parse(it), it) }
    }
}
