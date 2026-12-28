package com.buildkt.backend.auth

import com.password4j.BcryptFunction
import com.password4j.Password
import com.password4j.types.Bcrypt
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class PasswordHasherTest {

    private val hasher = PasswordHasher()

    @Test
    fun `hashes are salted Argon2id and verify only the right password`() {
        val first = hasher.hash("correct horse")
        val second = hasher.hash("correct horse")

        assertTrue(first.startsWith("\$argon2id\$"), first)
        assertNotEquals(first, second)
        assertTrue(hasher.verify("correct horse", first))
        assertFalse(hasher.verify("wrong horse", first))
        assertFalse(hasher.needsRehash(first))
    }

    @Test
    fun `bcrypt hashes from other auth services still verify and ask for a rehash`() {
        // bcrypt with cost 10, the format GoTrue (Supabase) stores
        val bcrypt = Password.hash("password").with(BcryptFunction.getInstance(Bcrypt.A, 10)).result

        assertTrue(bcrypt.startsWith("\$2a\$10\$"), bcrypt)
        assertTrue(hasher.verify("password", bcrypt))
        assertFalse(hasher.verify("Password", bcrypt))
        assertTrue(hasher.needsRehash(bcrypt))
    }

    @Test
    fun `unknown formats never verify`() {
        assertFalse(hasher.verify("password", "plain-text"))
    }
}
