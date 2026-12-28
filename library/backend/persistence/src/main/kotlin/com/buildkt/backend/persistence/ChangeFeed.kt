package com.buildkt.backend.persistence

import javax.sql.DataSource
import org.jetbrains.exposed.v1.core.Column
import org.jetbrains.exposed.v1.core.Op
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.greater
import org.jetbrains.exposed.v1.core.less
import org.jetbrains.exposed.v1.core.max
import org.jetbrains.exposed.v1.jdbc.JdbcTransaction
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.selectAll

/**
 * A table whose changes clients can follow. Its migration adds the `change_seq` column and the two triggers described
 * in `db/backend-changes`; the database numbers every write, so no code can forget to. Deletes must be soft.
 */
abstract class SyncedTable(name: String) : Table(name) {
    val updatedAtMillis: Column<Long> = long("updated_at_millis")
    val deletedAtMillis: Column<Long?> = long("deleted_at_millis").nullable()

    /** Set by the database; never write it. */
    val changeSeq: Column<Long> = long("change_seq").databaseGenerated()
}

/**
 * How far a client has got: it has seen every change up to [position], and started from nothing when deletions up to
 * [horizon] had already been purged, so it can't be missing those. To clients it's an opaque text.
 */
data class ChangeCursor(val position: Long, val horizon: Long) {
    override fun toString() = "$position.$horizon"

    companion object {
        /** The cursor printed as [text], or `null` if it isn't one. */
        fun parse(text: String): ChangeCursor? {
            val numbers = text.split('.').map { it.toLongOrNull()?.takeIf { number -> number >= 0 } ?: return null }
            return if (numbers.size == 2) ChangeCursor(numbers[0], numbers[1]) else null
        }
    }
}

/**
 * Delta sync on PostgreSQL. A client keeps a [ChangeCursor] and asks for what came after it. The numbers come from one
 * sequence shared by every [SyncedTable] and don't depend on anyone's clock.
 *
 * Read changes inside [Transactor.snapshot], so several tables are read as of one moment.
 */
object ChangeFeed {

    /** Creates the feed. Run it before the app's own migrations. */
    fun migrate(dataSource: DataSource) = migrate(
        dataSource,
        location = "classpath:db/backend-changes",
        historyTable = "flyway_history_backend_changes",
    )

    /** Holds back every other writer until this transaction ends, to compare a row and then write it safely. */
    fun lock(transaction: JdbcTransaction) {
        transaction.exec("SELECT pg_advisory_xact_lock(hashtext('change_feed'))") { }
    }

    /**
     * Where a client that sent [cursor] continues; without one, at the beginning. `null` when it must start over:
     * deletions it never saw were purged, or the cursor isn't from this database (it was restored or replaced).
     */
    fun resume(transaction: JdbcTransaction, cursor: ChangeCursor?): ChangeCursor? {
        val (horizon, last) = transaction.exec(
            "SELECT (SELECT change_seq FROM change_feed_horizon), last_value FROM change_feed_seq",
        ) {
            it.next()
            it.getLong(1) to it.getLong(2)
        }!!
        if (cursor == null) return ChangeCursor(position = 0, horizon = horizon)
        val missedDeletions = maxOf(cursor.position, cursor.horizon) < horizon
        return cursor.takeUnless { missedDeletions || it.position > last }
    }

    /**
     * The cursor for a client that has now seen every change to [tables] it may see. It moves past the changes it may
     * not see too: otherwise, purging those would make it start over for nothing.
     */
    fun caughtUp(cursor: ChangeCursor, tables: List<SyncedTable>): ChangeCursor {
        val newest = tables.maxOf { table ->
            val max = table.changeSeq.max()
            table.select(max).single()[max] ?: 0
        }
        return cursor.copy(position = maxOf(cursor.position, newest))
    }

    /** The first [limit] rows of [table] that match [visible] and changed after number [after], deletions included. */
    fun changes(table: SyncedTable, after: Long, limit: Int, visible: Op<Boolean> = Op.TRUE): List<ResultRow> =
        table.selectAll()
            .where { (table.changeSeq greater after) and visible }
            .orderBy(table.changeSeq to SortOrder.ASC)
            .limit(limit)
            .toList()

    /** Really deletes the rows of [table] soft-deleted before [deletedBefore] that match [purgeable]. */
    fun purge(
        transaction: JdbcTransaction,
        table: SyncedTable,
        deletedBefore: Long,
        purgeable: Op<Boolean> = Op.TRUE,
    ): Int {
        lock(transaction)
        // NULL (not deleted) is never less than anything
        val condition = (table.deletedAtMillis less deletedBefore) and purgeable
        val newest = table.changeSeq.max()
        val horizon = table.select(newest).where { condition }.single()[newest] ?: return 0
        transaction.exec("UPDATE change_feed_horizon SET change_seq = GREATEST(change_seq, $horizon)")
        return table.deleteWhere { condition }
    }
}
