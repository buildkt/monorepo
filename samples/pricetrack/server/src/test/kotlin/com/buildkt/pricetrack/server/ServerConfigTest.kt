package com.buildkt.pricetrack.server

import kotlin.io.path.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ServerConfigTest {

    private val required = mapOf(
        "DATABASE_URL" to "jdbc:postgresql://db:5432/pricetrack",
        "DATABASE_USER" to "pricetrack",
        "DATABASE_PASSWORD" to "db-password",
        "TOKEN_SECRET" to "a-production-secret-of-at-least-32-bytes",
    )

    @Test
    fun `reads the environment with defaults`() {
        val config = ServerConfig.fromEnvironment(required + ("PORT" to "9090"))

        assertEquals(9090, config.port)
        assertEquals("jdbc:postgresql://db:5432/pricetrack", config.database.jdbcUrl)
        assertEquals("pricetrack", config.tokens.issuer)
        assertEquals(Path("./data/storage"), config.storageDirectory)
        assertEquals(20, config.authRateLimitPerMinute)
    }

    @Test
    fun `a missing required variable names itself`() {
        val error = assertFailsWith<IllegalStateException> { ServerConfig.fromEnvironment(required - "TOKEN_SECRET") }

        assertTrue("TOKEN_SECRET" in error.message.orEmpty())
    }

    @Test
    fun `short token secrets are rejected and secrets never print`() {
        assertFailsWith<IllegalArgumentException> {
            ServerConfig.fromEnvironment(required + ("TOKEN_SECRET" to "too-short"))
        }
        val printed = ServerConfig.fromEnvironment(required).toString()
        assertFalse("db-password" in printed || "a-production-secret" in printed, printed)
    }
}
