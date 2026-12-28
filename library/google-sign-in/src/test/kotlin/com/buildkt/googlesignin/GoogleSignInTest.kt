package com.buildkt.googlesignin

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class GoogleSignInTest {

    @Test
    fun `the nonce is hashed the way the server hashes it`() {
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", sha256Hex("abc"))
    }

    @Test
    fun `tokens never print`() {
        assertFalse("secret" in GoogleIdToken("secret-token", "secret-nonce").toString())
    }
}
