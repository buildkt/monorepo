package com.buildkt.pricetrack.data.local

import com.buildkt.pricetrack.domain.Session
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SessionTest {

    @Test
    fun `Session data class holds tokens and expiration details`() {
        val session = Session(
            accessToken = "access_123",
            refreshToken = "refresh_456",
            userId = "user_789",
            email = "test@example.com",
            expiresAt = 1000L
        )

        assertEquals("access_123", session.accessToken)
        assertEquals("refresh_456", session.refreshToken)
        assertEquals("user_789", session.userId)
        assertEquals("test@example.com", session.email)
        assertEquals(1000L, session.expiresAt)
    }

    @Test
    fun `Session data class supports nullable optional fields`() {
        val session = Session(
            accessToken = "access_123",
            refreshToken = "refresh_456",
            userId = "user_789"
        )

        assertNull(session.email)
        assertNull(session.expiresAt)
    }
}
