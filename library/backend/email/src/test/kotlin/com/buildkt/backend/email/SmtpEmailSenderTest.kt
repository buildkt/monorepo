package com.buildkt.backend.email

import com.icegreen.greenmail.util.GreenMail
import com.icegreen.greenmail.util.ServerSetup
import jakarta.mail.internet.MimeMultipart
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFalse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest

class SmtpEmailSenderTest {

    private val server = GreenMail(ServerSetup(0, "127.0.0.1", ServerSetup.PROTOCOL_SMTP)).apply { start() }
    private val email = Email("ada@example.com", "Confirm your email \u2713", "Hello", "<p>Hello</p>")

    @AfterTest
    fun stop() = server.stop()

    @Test
    fun `sends a text and an HTML body`() = runTest {
        sender(startTls = false).send(email)

        val message = server.receivedMessages.single()
        assertEquals("ada@example.com", message.allRecipients.single().toString())
        assertEquals("Confirm your email \u2713", message.subject)
        val parts = message.content as MimeMultipart
        assertEquals("Hello", parts.getBodyPart(0).content.toString().trim())
        assertEquals("<p>Hello</p>", parts.getBodyPart(1).content.toString().trim())
    }

    @Test
    fun `refuses to send unencrypted when TLS is required`() = runTest {
        assertFails { sender(startTls = true).send(email) }
        assertEquals(0, server.receivedMessages.size)
    }

    @Test
    fun `settings don't print the password`() {
        val settings = SmtpSettings("smtp.test", username = "user", password = "hunter2", from = "a@b.test")
        assertFalse("hunter2" in settings.toString())
    }

    private fun sender(startTls: Boolean) = SmtpEmailSender(
        SmtpSettings("127.0.0.1", server.smtp.port, from = "PriceTrack <no-reply@example.com>", startTls = startTls),
        Dispatchers.Unconfined,
    )
}
