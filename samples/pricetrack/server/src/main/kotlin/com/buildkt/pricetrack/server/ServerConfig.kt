package com.buildkt.pricetrack.server

import com.buildkt.backend.auth.TokenSettings
import com.buildkt.backend.email.SmtpSettings
import com.buildkt.backend.persistence.DatabaseSettings
import java.nio.file.Path
import kotlin.io.path.Path

/** Which Android app opens the links in emails; see `LinkRoutes`. */
data class AppLinks(
    val packageName: String,
    val certificateFingerprints: List<String> = emptyList(),
    val debugScheme: String? = null,
)

/**
 * Everything the server reads from its environment. Secrets (database password, token secret) only ever come from
 * environment variables, never from files in the repository.
 *
 * | Variable | Default | |
 * |---|---|---|
 * | `PORT` | `8080` | |
 * | `DATABASE_URL` | required | `jdbc:postgresql://host:5432/pricetrack` |
 * | `DATABASE_USER`, `DATABASE_PASSWORD` | required | |
 * | `TOKEN_SECRET` | required | at least 32 bytes, e.g. `openssl rand -base64 48` |
 * | `TOKEN_ISSUER`, `TOKEN_AUDIENCE` | `pricetrack`, `pricetrack-app` | |
 * | `STORAGE_DIR` | `./data/storage` | where uploaded images are kept |
 * | `AUTH_RATE_LIMIT_PER_MINUTE` | `20` | per client address, on the auth routes |
 * | `PUBLIC_URL` | required | where users reach the server, for the links in emails: `https://api.example.com` |
 * | `EMAIL_DELIVERY` | `smtp` | or `console`, which logs emails instead of sending them: development only |
 * | `SMTP_HOST`, `EMAIL_FROM` | required for `smtp` | |
 * | `SMTP_PORT`, `SMTP_USER`, `SMTP_PASSWORD` | `587`, none, none | |
 * | `SMTP_STARTTLS` | `true` | `false` only for a local mail catcher |
 * | `GOOGLE_CLIENT_ID` | none | the Google Cloud project's *web* client id; without it Google sign-in is off |
 * | `ANDROID_PACKAGE` | `com.buildkt.pricetrack` | the app that opens the links |
 * | `ANDROID_CERT_SHA256` | none | its signing certificates' fingerprints, comma-separated |
 * | `DEBUG_LINK_SCHEME` | none | adds a `<scheme>://` link to the link pages, for debug builds |
 */
data class ServerConfig(
    val port: Int,
    val database: DatabaseSettings,
    val tokens: TokenSettings,
    val storageDirectory: Path,
    val authRateLimitPerMinute: Int,
    val publicUrl: String,
    /** `null` writes emails to the log. */
    val smtp: SmtpSettings?,
    val googleClientId: String?,
    val appLinks: AppLinks,
) {
    companion object {
        fun fromEnvironment(environment: Map<String, String> = System.getenv()): ServerConfig {
            fun required(name: String) = environment[name]?.takeIf { it.isNotBlank() }
                ?: error("Set the $name environment variable (see samples/pricetrack/server/README.md)")
            fun optional(name: String) = environment[name]?.takeIf { it.isNotBlank() }
            fun optional(name: String, default: String) = optional(name) ?: default

            return ServerConfig(
                port = optional("PORT", "8080").toInt(),
                database = DatabaseSettings(
                    jdbcUrl = required("DATABASE_URL"),
                    username = required("DATABASE_USER"),
                    password = required("DATABASE_PASSWORD"),
                ),
                tokens = TokenSettings(
                    issuer = optional("TOKEN_ISSUER", "pricetrack"),
                    audience = optional("TOKEN_AUDIENCE", "pricetrack-app"),
                    secret = required("TOKEN_SECRET"),
                ),
                storageDirectory = Path(optional("STORAGE_DIR", "./data/storage")),
                authRateLimitPerMinute = optional("AUTH_RATE_LIMIT_PER_MINUTE", "20").toInt(),
                publicUrl = required("PUBLIC_URL"),
                smtp = when (val delivery = optional("EMAIL_DELIVERY", "smtp")) {
                    "console" -> null
                    "smtp" -> SmtpSettings(
                        host = required("SMTP_HOST"),
                        port = optional("SMTP_PORT", "587").toInt(),
                        username = optional("SMTP_USER"),
                        password = optional("SMTP_PASSWORD"),
                        from = required("EMAIL_FROM"),
                        startTls = optional("SMTP_STARTTLS", "true").toBooleanStrict(),
                    )
                    else -> error("EMAIL_DELIVERY must be smtp or console, not $delivery")
                },
                googleClientId = optional("GOOGLE_CLIENT_ID"),
                appLinks = AppLinks(
                    packageName = optional("ANDROID_PACKAGE", "com.buildkt.pricetrack"),
                    certificateFingerprints = optional("ANDROID_CERT_SHA256", "").split(",")
                        .map { it.trim() }.filter { it.isNotEmpty() },
                    debugScheme = optional("DEBUG_LINK_SCHEME"),
                ),
            )
        }
    }
}
