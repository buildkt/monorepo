package com.buildkt.backend.testing

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres
import java.util.UUID

/**
 * A real PostgreSQL for tests, without Docker: one embedded server per test JVM (started on first use, stopped at
 * exit), and a fresh, empty database per [newDatabase] call, so tests never see each other's rows.
 *
 * The binaries come from `io.zonky.test:embedded-postgres` for Linux, macOS and Windows, so the same tests run on a
 * laptop and in CI.
 */
object TestPostgres {

    private val server: EmbeddedPostgres by lazy {
        EmbeddedPostgres.builder().start().also { postgres ->
            Runtime.getRuntime().addShutdownHook(Thread { postgres.close() })
        }
    }

    /** Creates an empty database and returns how to connect to it. */
    fun newDatabase(): TestDatabase {
        val name = "test_" + UUID.randomUUID().toString().replace("-", "")
        server.postgresDatabase.connection.use { connection ->
            connection.createStatement().use { it.execute("CREATE DATABASE $name") }
        }
        return TestDatabase(jdbcUrl = server.getJdbcUrl(USER, name), username = USER, password = USER)
    }

    private const val USER = "postgres"
}

/** Connection details of a database created by [TestPostgres.newDatabase]. */
data class TestDatabase(val jdbcUrl: String, val username: String, val password: String)
