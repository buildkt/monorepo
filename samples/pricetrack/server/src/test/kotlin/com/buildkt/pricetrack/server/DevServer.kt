package com.buildkt.pricetrack.server

import com.buildkt.backend.testing.TestPostgres

/**
 * Runs the server for local development without Docker or a database install: an embedded PostgreSQL (empty on every
 * start), uploads in `build/dev-storage`, and a fixed development token secret.
 *
 * `./gradlew :samples:pricetrack:server:runDev`, then point the app at `http://10.0.2.2:8080/` (emulator).
 * Never use it in production: the database is thrown away when it stops.
 */
fun main() {
    val database = TestPostgres.newDatabase()
    val environment = System.getenv() + mapOf(
        "DATABASE_URL" to database.jdbcUrl,
        "DATABASE_USER" to database.username,
        "DATABASE_PASSWORD" to database.password,
        "TOKEN_SECRET" to "development-only-secret-not-for-production",
        "STORAGE_DIR" to (System.getenv("STORAGE_DIR") ?: "build/dev-storage"),
    )
    runServer(ServerConfig.fromEnvironment(environment))
}
