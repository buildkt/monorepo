package com.buildkt.backend.email

import org.slf4j.LoggerFactory

/** One message to one recipient, always with a plain [text] body next to the [html] one. */
data class Email(val to: String, val subject: String, val text: String, val html: String)

/** Delivers an [Email], or throws when the provider doesn't accept it. */
fun interface EmailSender {
    suspend fun send(email: Email)
}

/**
 * Writes emails to the log instead of sending them, so links can be copied from the console during development.
 * Never use it in production: the links it logs sign people in.
 */
class ConsoleEmailSender : EmailSender {
    private val log = LoggerFactory.getLogger(ConsoleEmailSender::class.java)

    override suspend fun send(email: Email) {
        log.info("Email to {}\nSubject: {}\n\n{}", email.to, email.subject, email.text)
    }
}
