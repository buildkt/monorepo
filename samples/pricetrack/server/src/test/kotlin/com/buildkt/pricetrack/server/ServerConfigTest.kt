package com.buildkt.pricetrack.server

import kotlin.io.path.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ServerConfigTest {

    private val required = mapOf(
        "DATABASE_URL" to "jdbc:postgresql://db:5432/pricetrack",
        "DATABASE_USER" to "pricetrack",
        "DATABASE_PASSWORD" to "db-password",
        "TOKEN_SECRET" to "a-production-secret-of-at-least-32-bytes",
        "PUBLIC_URL" to "https://api.example.com",
        "SMTP_HOST" to "smtp.example.com",
        "SMTP_USER" to "pricetrack",
        "SMTP_PASSWORD" to "smtp-password",
        "EMAIL_FROM" to "PriceTrack <no-reply@example.com>",
    )

    @Test
    fun `reads the environment with defaults`() {
        val config = ServerConfig.fromEnvironment(required + ("PORT" to "9090"))

        assertEquals(9090, config.port)
        assertEquals("jdbc:postgresql://db:5432/pricetrack", config.database.jdbcUrl)
        assertEquals("pricetrack", config.tokens.issuer)
        assertEquals(Path("./data/storage"), config.storageDirectory)
        assertEquals(20, config.authRateLimitPerMinute)
        assertEquals(true, config.smtp?.startTls)
        assertEquals(emptyList(), config.appLinks.certificateFingerprints)
    }

    @Test
    fun `logging emails instead of sending them has to be asked for`() {
        assertFailsWith<IllegalStateException> { ServerConfig.fromEnvironment(required - "SMTP_HOST") }
        assertNull(ServerConfig.fromEnvironment(required - "SMTP_HOST" + ("EMAIL_DELIVERY" to "console")).smtp)
    }

    @Test
    fun `a bucket needs its keys and replaces the storage folder`() {
        val bucket = required + mapOf("S3_BUCKET" to "images", "S3_ACCESS_KEY_ID" to "key-id")

        assertNull(ServerConfig.fromEnvironment(required).s3)
        assertFailsWith<IllegalStateException> { ServerConfig.fromEnvironment(bucket) }
        val s3 = ServerConfig.fromEnvironment(bucket + ("S3_SECRET_ACCESS_KEY" to "s3-secret")).s3
        assertEquals("images" to "auto", s3?.bucket to s3?.region)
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
        val optional = mapOf(
            "S3_BUCKET" to "images",
            "S3_ACCESS_KEY_ID" to "key-id",
            "S3_SECRET_ACCESS_KEY" to "s3-secret",
            "METRICS_TOKEN" to "metrics-secret",
        )
        val printed = ServerConfig.fromEnvironment(required + optional).toString()
        val secrets = listOf("db-password", "a-production-secret", "smtp-password", "s3-secret", "metrics-secret")
        assertFalse(secrets.any { it in printed }, printed)
    }
}
