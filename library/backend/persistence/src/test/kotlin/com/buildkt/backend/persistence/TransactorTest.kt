package com.buildkt.backend.persistence

import com.buildkt.backend.testing.TestPostgres
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll

class TransactorTest {

    private object Notes : Table("notes") {
        val text = text("text").uniqueIndex()
    }

    private val database = TestPostgres.newDatabase()
    private val dataSource = pooledDataSource(
        DatabaseSettings(database.jdbcUrl, database.username, database.password, maximumPoolSize = 2),
    )

    @Test
    fun `migrations run once per history table`() {
        migrate(dataSource, "classpath:db/persistence-test", "flyway_test_history")
        migrate(dataSource, "classpath:db/persistence-test", "flyway_test_history")

        dataSource.connection.use { connection ->
            val rows = connection.createStatement()
                .executeQuery("SELECT count(*) FROM flyway_test_history WHERE version = '1' AND success")
            rows.next()
            assertEquals(1, rows.getInt(1))
        }
    }

    @Test
    fun `a transaction commits on return and rolls back on failure`() = runTest {
        migrate(dataSource, "classpath:db/persistence-test", "flyway_test_history")
        val transactor = Transactor(dataSource, StandardTestDispatcher(testScheduler))

        transactor.transaction { Notes.insert { it[text] = "kept" } }
        assertFailsWith<IllegalStateException> {
            transactor.transaction {
                Notes.insert { it[text] = "rolled back" }
                error("boom")
            }
        }

        assertEquals(listOf("kept"), transactor.transaction { Notes.selectAll().map { it[Notes.text] } })
    }

    @Test
    fun `a duplicate key is recognised as a unique violation`() = runTest {
        migrate(dataSource, "classpath:db/persistence-test", "flyway_test_history")
        val transactor = Transactor(dataSource, StandardTestDispatcher(testScheduler))
        transactor.transaction { Notes.insert { it[text] = "once" } }

        val failure = runCatching { transactor.transaction { Notes.insert { it[text] = "once" } } }.exceptionOrNull()

        assertTrue(failure?.isUniqueViolation() == true, "$failure")
        assertTrue(transactor.isReachable())
    }

    @Test
    fun `contains patterns escape wildcards`() {
        assertEquals("%50\\% off\\_now\\\\%", containsPattern("50% off_now\\"))
    }
}
