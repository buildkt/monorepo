package com.buildkt.habittrack.data.mapper

import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteException
import android.database.sqlite.SQLiteFullException
import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.AppErrorException
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest

class ErrorMapperTest {

    @Test
    fun `maps storage exceptions to their local error`() {
        val expected = mapOf(
            SQLiteFullException() to AppError.LocalType.DISK_FULL,
            SQLiteConstraintException() to AppError.LocalType.CONSTRAINT_VIOLATION,
            SQLiteException() to AppError.LocalType.IO_ERROR,
            IOException() to AppError.LocalType.IO_ERROR,
        )

        expected.forEach { (exception, type) ->
            assertEquals(type, assertIs<AppError.Local>(exception.toAppError()).type)
        }
    }

    @Test
    fun `maps anything else to Unknown and keeps errors already mapped`() {
        val cause = IllegalStateException()

        assertEquals(AppError.Unknown(cause), cause.toAppError())
        assertEquals(
            AppError.ValidationError.EmptyName,
            AppErrorException(AppError.ValidationError.EmptyName).toAppError(),
        )
    }

    @Test
    fun `calls and flows throw the mapped error, and let cancellation through`() = runTest {
        val fromCall = assertFailsWith<AppErrorException> { runDataCatching { throw IOException() } }
        val fromFlow = assertFailsWith<AppErrorException> {
            flow<Int> { throw IOException() }.catchingDataErrors().first()
        }

        assertEquals(AppError.LocalType.IO_ERROR, assertIs<AppError.Local>(fromCall.error).type)
        assertEquals(AppError.LocalType.IO_ERROR, assertIs<AppError.Local>(fromFlow.error).type)
        assertFailsWith<CancellationException> { runDataCatching { throw CancellationException() } }
    }
}
