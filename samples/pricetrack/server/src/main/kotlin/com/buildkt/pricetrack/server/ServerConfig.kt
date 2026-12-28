package com.buildkt.pricetrack.server

import com.buildkt.backend.auth.TokenSettings
import com.buildkt.backend.persistence.DatabaseSettings
import java.nio.file.Path
import kotlin.io.path.Path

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
 */
data class ServerConfig(
    val port: Int,
    val database: DatabaseSettings,
    val tokens: TokenSettings,
    val storageDirectory: Path,
    val authRateLimitPerMinute: Int,
) {
    companion object {
        fun fromEnvironment(environment: Map<String, String> = System.getenv()): ServerConfig {
            fun required(name: String) = environment[name]?.takeIf { it.isNotBlank() }
                ?: error("Set the $name environment variable (see samples/pricetrack/server/README.md)")
            fun optional(name: String, default: String) = environment[name]?.takeIf { it.isNotBlank() } ?: default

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
            )
        }
    }
}
