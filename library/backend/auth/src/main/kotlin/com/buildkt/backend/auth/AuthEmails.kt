package com.buildkt.backend.auth

import com.buildkt.backend.email.Email
import com.buildkt.backend.email.EmailSender

/** Sends the emails of the account flows. The tokens are secrets: they belong in the email and nowhere else. */
interface AuthEmails {
    suspend fun sendVerification(to: String, token: String)

    suspend fun sendPasswordReset(to: String, token: String)
}

/**
 * Plain English emails with one link each: `<publicUrl>/verify?token=…` and `<publicUrl>/reset?token=…`, which the app
 * opens as App Links.
 */
class LinkAuthEmails(private val sender: EmailSender, private val appName: String, publicUrl: String) : AuthEmails {

    private val baseUrl = publicUrl.removeSuffix("/")

    override suspend fun sendVerification(to: String, token: String) = sender.send(
        email(
            to = to,
            subject = "Confirm your email for $appName",
            intro = "Confirm this email address to finish creating your $appName account.",
            action = "Confirm email",
            link = "$baseUrl$VERIFY_PATH?token=$token",
            outro = "The link works once, for 24 hours. If you didn't create an account, ignore this email.",
        ),
    )

    override suspend fun sendPasswordReset(to: String, token: String) = sender.send(
        email(
            to = to,
            subject = "Reset your $appName password",
            intro = "Someone asked to reset the password of your $appName account.",
            action = "Choose a new password",
            link = "$baseUrl$RESET_PATH?token=$token",
            outro = "The link works once, for 30 minutes. If it wasn't you, ignore this email: nothing changes.",
        ),
    )

    private fun email(to: String, subject: String, intro: String, action: String, link: String, outro: String) = Email(
        to = to,
        subject = subject,
        text = "$intro\n\n$action: $link\n\n$outro\n",
        html = "<p>${intro.escaped()}</p><p><a href=\"${link.escaped()}\">${action.escaped()}</a></p>" +
            "<p>${outro.escaped()}</p>",
    )

    private fun String.escaped() = replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
        .replace("\"", "&quot;")

    companion object {
        const val VERIFY_PATH = "/verify"
        const val RESET_PATH = "/reset"
    }
}
