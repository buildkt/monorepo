package com.buildkt.backend.email

import jakarta.mail.Authenticator
import jakarta.mail.Message
import jakarta.mail.PasswordAuthentication
import jakarta.mail.Session
import jakarta.mail.Transport
import jakarta.mail.internet.InternetAddress
import jakarta.mail.internet.MimeBodyPart
import jakarta.mail.internet.MimeMessage
import jakarta.mail.internet.MimeMultipart
import java.util.Properties
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/**
 * How to reach the SMTP server. Every transactional email provider offers SMTP, so changing provider is a change of
 * settings. [startTls] requires an encrypted connection; only turn it off for a local mail catcher.
 */
data class SmtpSettings(
    val host: String,
    val port: Int = 587,
    val username: String? = null,
    val password: String? = null,
    val from: String,
    val startTls: Boolean = true,
) {
    override fun toString() =
        "SmtpSettings(host=$host, port=$port, username=$username, password=***, from=$from, startTls=$startTls)"
}

/** Sends through an SMTP server, on [ioDispatcher] since the mail API blocks. */
class SmtpEmailSender(private val settings: SmtpSettings, private val ioDispatcher: CoroutineDispatcher) :
    EmailSender {

    private val session: Session = Session.getInstance(
        Properties().apply {
            put("mail.smtp.host", settings.host)
            put("mail.smtp.port", settings.port.toString())
            put("mail.smtp.auth", (settings.username != null).toString())
            put("mail.smtp.starttls.enable", settings.startTls.toString())
            put("mail.smtp.starttls.required", settings.startTls.toString())
            put("mail.smtp.ssl.checkserveridentity", "true")
            put("mail.smtp.connectiontimeout", TIMEOUT_MILLIS)
            put("mail.smtp.timeout", TIMEOUT_MILLIS)
            put("mail.smtp.writetimeout", TIMEOUT_MILLIS)
        },
        settings.username?.let { username ->
            object : Authenticator() {
                override fun getPasswordAuthentication() =
                    PasswordAuthentication(username, settings.password.orEmpty())
            }
        },
    )

    override suspend fun send(email: Email) = withContext(ioDispatcher) {
        val message = MimeMessage(session).apply {
            setFrom(InternetAddress(settings.from))
            setRecipient(Message.RecipientType.TO, InternetAddress(email.to, true))
            setSubject(email.subject, CHARSET)
            // The last alternative is the preferred one
            setContent(
                MimeMultipart(
                    "alternative",
                    MimeBodyPart().apply { setText(email.text, CHARSET, "plain") },
                    MimeBodyPart().apply { setText(email.html, CHARSET, "html") },
                ),
            )
        }
        Transport.send(message)
    }

    private companion object {
        const val CHARSET = "UTF-8"
        const val TIMEOUT_MILLIS = "10000"
    }
}
