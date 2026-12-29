package com.buildkt.pricetrack.data.mapper

import androidx.sqlite.SQLiteException
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.AppError.Data.LocalType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs

/** With the errors the bundled SQLite really throws, as their type is only in the message. */
class DesktopErrorMapperTest {

    @Test
    fun `a broken constraint`() =
        assertEquals(LocalType.CONSTRAINT_VIOLATION, errorOf("INSERT INTO t VALUES (1)", "INSERT INTO t VALUES (1)"))

    @Test
    fun `a full disk`() = assertEquals(
        LocalType.DISK_FULL,
        errorOf("PRAGMA max_page_count = 2", "CREATE TABLE big (data)", "INSERT INTO big VALUES (zeroblob(100000))"),
    )

    @Test
    fun `anything else`() = assertEquals(LocalType.IO_ERROR, errorOf("SELECT * FROM missing"))

    private fun errorOf(vararg statements: String): LocalType {
        val connection = BundledSQLiteDriver().open(":memory:")
        try {
            connection.execSQL("CREATE TABLE t (id INTEGER PRIMARY KEY)")
            val error = assertFailsWith<SQLiteException> { statements.forEach(connection::execSQL) }
            return assertIs<AppError.Data.Local>(error.toAppError()).type
        } finally {
            connection.close()
        }
    }
}
