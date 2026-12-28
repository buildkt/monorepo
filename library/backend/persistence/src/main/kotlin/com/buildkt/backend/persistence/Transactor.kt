package com.buildkt.backend.persistence

import java.sql.Connection
import javax.sql.DataSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.JdbcTransaction
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

/**
 * Runs Exposed transactions off the request threads.
 *
 * JDBC blocks, so every [transaction] runs on [ioDispatcher], which the server's composition root injects (the
 * blocking-IO dispatcher in production, a test dispatcher in tests), like the Android side's `@IoDispatcher`.
 * Repositories take a [Transactor] and never open transactions themselves.
 */
class Transactor(dataSource: DataSource, private val ioDispatcher: CoroutineDispatcher) {

    private val database: Database = Database.connect(dataSource)

    /** Runs [block] in one transaction: committed when it returns, rolled back when it throws. */
    suspend fun <T> transaction(block: JdbcTransaction.() -> T): T = withContext(ioDispatcher) {
        transaction(database) { block() }
    }

    /** Runs a read-only [block] that sees the database as of one moment, however many queries it makes. */
    suspend fun <T> snapshot(block: JdbcTransaction.() -> T): T = withContext(ioDispatcher) {
        transaction(database, transactionIsolation = Connection.TRANSACTION_REPEATABLE_READ, readOnly = true) {
            block()
        }
    }

    /** `true` if the database answers; for readiness checks. */
    suspend fun isReachable(): Boolean = runCatching { transaction { exec("SELECT 1") { true } ?: false } }
        .getOrDefault(false)
}
