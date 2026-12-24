package com.buildkt.backend.persistence

import com.buildkt.backend.testing.TestPostgres
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.update

class ChangeFeedTest {

    private object Things : SyncedTable("things") {
        val id = integer("id")
    }

    private val database = TestPostgres.newDatabase()
    private val dataSource =
        pooledDataSource(DatabaseSettings(database.jdbcUrl, database.username, database.password, maximumPoolSize = 3))
    private val transactor = Transactor(dataSource, Dispatchers.Unconfined)

    init {
        ChangeFeed.migrate(dataSource)
        dataSource.connection.use { connection ->
            connection.createStatement().use {
                it.execute(
                    """
                    CREATE TABLE things (id INT PRIMARY KEY, updated_at_millis BIGINT NOT NULL,
                        deleted_at_millis BIGINT, change_seq BIGINT NOT NULL DEFAULT nextval('change_feed_seq'));
                    CREATE TRIGGER lock BEFORE INSERT OR UPDATE ON things
                        FOR EACH STATEMENT EXECUTE FUNCTION change_feed_lock();
                    CREATE TRIGGER stamp BEFORE INSERT OR UPDATE ON things
                        FOR EACH ROW EXECUTE FUNCTION change_feed_stamp();
                    """.trimIndent(),
                )
            }
            connection.commit()
        }
    }

    @AfterTest
    fun close() = dataSource.close()

    @Test
    fun `a cursor gets each change after it once, in order, page by page`() = runTest {
        (1..3).forEach { insert(it) }
        val (first, cursor) = changes(after = 0, limit = 2)
        assertEquals(listOf(1, 2), first)
        val (rest, end) = changes(after = cursor)
        assertEquals(listOf(3), rest)

        delete(1, at = 10)
        assertEquals(listOf(1), changes(after = end).first)
    }

    @Test
    fun `a slow writer can't hide its change behind a faster one`() = runTest {
        val firstWrote = CountDownLatch(1)
        val firstMayCommit = CountDownLatch(1)
        val slow = thread {
            dataSource.connection.use {
                it.createStatement().execute("INSERT INTO things (id, updated_at_millis) VALUES (1, 0)")
                firstWrote.countDown()
                firstMayCommit.await(30, TimeUnit.SECONDS)
                it.commit()
            }
        }
        firstWrote.await(30, TimeUnit.SECONDS)
        val fast = thread {
            dataSource.connection.use {
                it.createStatement().execute("INSERT INTO things (id, updated_at_millis) VALUES (2, 0)")
                it.commit()
            }
        }

        fast.join(300) // Has to wait for the slow one
        val (seen, cursor) = changes(after = 0)
        firstMayCommit.countDown()
        slow.join()
        fast.join()

        assertEquals(emptyList(), seen)
        assertEquals(listOf(1, 2), changes(after = cursor).first)
    }

    @Test
    fun `purging deletions expires the cursors that missed them`() = runTest {
        insert(1)
        val start = assertNotNull(resume(null))
        val old = start.copy(position = changes(after = 0).second)
        delete(1, at = 10)
        insert(2)
        val current = caughtUp(start)

        assertEquals(0, purge(deletedBefore = 10))
        assertEquals(old, resume(old))
        assertEquals(1, purge(deletedBefore = 11))

        assertNull(resume(old))
        assertEquals(current, resume(current))
        assertNull(resume(current.copy(position = current.position + 100)), "from another database")
        assertEquals(listOf(2), changes(after = 0).first)
    }

    @Test
    fun `a client that starts after a purge isn't told to start over halfway`() = runTest {
        insert(1)
        insert(2)
        insert(3)
        delete(3, at = 10)
        purge(deletedBefore = 11)

        val start = assertNotNull(resume(null))
        val halfway = start.copy(position = changes(after = 0, limit = 1).second)
        assertEquals(halfway, resume(halfway))

        delete(2, at = 20)
        purge(deletedBefore = 21)
        assertNull(resume(halfway), "missed a deletion purged since")
    }

    /** The SQL is the one in samples/pricetrack/server/README.md, under "Backups". */
    @Test
    fun `after restoring a backup every client starts over once`() = runTest {
        insert(1)
        val before = caughtUp(assertNotNull(resume(null)))
        transactor.transaction {
            exec("SELECT setval('change_feed_seq', last_value + 1000000) FROM change_feed_seq") { }
            exec("UPDATE change_feed_horizon SET change_seq = (SELECT last_value FROM change_feed_seq)")
        }

        assertNull(resume(before))
        val after = caughtUp(assertNotNull(resume(null)))
        assertEquals(after, resume(after))
        insert(2)
        assertEquals(listOf(2), changes(after = after.position).first)
    }

    @Test
    fun `a cursor survives being sent to the client`() {
        val cursor = ChangeCursor(position = 12, horizon = 7)
        assertEquals(cursor, ChangeCursor.parse(cursor.toString()))
        listOf("", "12", "a.b", "-1.0", "1.2.3").forEach { assertNull(ChangeCursor.parse(it), it) }
    }

    private suspend fun insert(id: Int) = transactor.transaction {
        Things.insert {
            it[Things.id] = id
            it[updatedAtMillis] = 0
        }
    }

    private suspend fun delete(id: Int, at: Long) = transactor.transaction {
        Things.update({ Things.id eq id }) { it[deletedAtMillis] = at }
    }

    private suspend fun changes(after: Long, limit: Int = 10): Pair<List<Int>, Long> = transactor.snapshot {
        val rows = ChangeFeed.changes(Things, after, limit)
        rows.map { it[Things.id] } to (rows.lastOrNull()?.get(Things.changeSeq) ?: after)
    }

    private suspend fun resume(cursor: ChangeCursor?) = transactor.snapshot { ChangeFeed.resume(this, cursor) }

    private suspend fun caughtUp(cursor: ChangeCursor) =
        transactor.snapshot { ChangeFeed.caughtUp(cursor, listOf(Things)) }

    private suspend fun purge(deletedBefore: Long) =
        transactor.transaction { ChangeFeed.purge(this, Things, deletedBefore) }
}
