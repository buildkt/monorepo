package com.buildkt.pricetrack.data.remote

import com.buildkt.pricetrack.api.ApiRoutes.Links
import io.ktor.http.URLParserException
import io.ktor.http.Url

/** A link the server emailed, opened on this device. Printing one never shows its token. */
sealed interface AccountLink {
    val token: String

    class VerifyEmail(override val token: String) : AccountLink

    class ResetPassword(override val token: String) : AccountLink

    companion object {
        /**
         * Reads `https://<host>/verify?token=…`, or a debug build's `<scheme>://verify?token=…`. Any app can send any
         * URL, so whatever doesn't look like one of our links is `null`.
         */
        fun parse(url: String): AccountLink? {
            val parsed = try {
                Url(url)
            } catch (_: URLParserException) {
                return null
            }
            val token = parsed.parameters[Links.TOKEN]?.takeIf(TOKEN::matches) ?: return null
            val path = if (parsed.protocol.name == "https") parsed.encodedPath else "/${parsed.host}"
            return when (path) {
                Links.VERIFY_EMAIL -> VerifyEmail(token)
                Links.RESET_PASSWORD -> ResetPassword(token)
                else -> null
            }
        }

        private val TOKEN = Regex("[A-Za-z0-9_-]{1,128}")
    }
}
