package com.buildkt.pricetrack.data.mapper

import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteFullException
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.AppErrorException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException

class ErrorMapperTest {

    @Test
    fun `maps SocketTimeoutException to Network REQUEST_TIMEOUT`() {
        val error = SocketTimeoutException("timeout").toAppError()
        assertTrue(error is AppError.Data.Network)
        assertEquals(AppError.Data.NetworkType.REQUEST_TIMEOUT, error.type)
    }

    @Test
    fun `maps IOException and UnknownHostException to Network NO_INTERNET`() {
        val ioError = IOException("Network down").toAppError()
        assertTrue(ioError is AppError.Data.Network)
        assertEquals(AppError.Data.NetworkType.NO_INTERNET, ioError.type)

        val hostError = UnknownHostException("Host not found").toAppError()
        assertTrue(hostError is AppError.Data.Network)
        assertEquals(AppError.Data.NetworkType.NO_INTERNET, hostError.type)
    }

    @Test
    fun `maps SerializationException to Network SERIALIZATION`() {
        val error = SerializationException("Bad json").toAppError()
        assertTrue(error is AppError.Data.Network)
        assertEquals(AppError.Data.NetworkType.SERIALIZATION, error.type)
    }

    @Test
    fun `maps SQLiteFullException to Local DISK_FULL`() {
        val error = SQLiteFullException("Disk full").toAppError()
        assertTrue(error is AppError.Data.Local)
        assertEquals(AppError.Data.LocalType.DISK_FULL, error.type)
    }

    @Test
    fun `maps SQLiteConstraintException to Local CONSTRAINT_VIOLATION`() {
        val error = SQLiteConstraintException("Unique constraint").toAppError()
        assertTrue(error is AppError.Data.Local)
        assertEquals(AppError.Data.LocalType.CONSTRAINT_VIOLATION, error.type)
    }

    @Test
    fun `maps unknown exception to AppError Unknown`() {
        val cause = IllegalArgumentException("Custom error")
        val error = cause.toAppError()
        assertTrue(error is AppError.Unknown)
        assertEquals(cause, error.throwable)
    }

    @Test
    fun `runDataCatching wraps thrown exception in AppErrorException`() = runTest {
        val exception = assertFailsWith<AppErrorException> {
            runDataCatching {
                throw IOException("Connection failed")
            }
        }
        assertTrue(exception.error is AppError.Data.Network)
        assertEquals(AppError.Data.NetworkType.NO_INTERNET, (exception.error as AppError.Data.Network).type)
    }
}
