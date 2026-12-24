package com.buildkt.habittrack.data.mapper

import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteException
import android.database.sqlite.SQLiteFullException
import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.AppErrorException
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch

/** Maps the data layer's exceptions to [AppError]. */
fun Throwable.toAppError(): AppError = when (this) {
    is AppErrorException -> error
    is SQLiteFullException -> AppError.Local(type = AppError.LocalType.DISK_FULL, message = message)
    is SQLiteConstraintException -> AppError.Local(type = AppError.LocalType.CONSTRAINT_VIOLATION, message = message)
    is SQLiteException, is IOException -> AppError.Local(type = AppError.LocalType.IO_ERROR, message = message)
    else -> AppError.Unknown(this)
}

/** Runs [block], wrapping any exception into an [AppErrorException] with its [AppError]. */
suspend fun <T> runDataCatching(block: suspend () -> T): T = try {
    block()
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    throw AppErrorException(e.toAppError())
}

/** Like [runDataCatching], for what reading this flow throws. */
fun <T> Flow<T>.catchingDataErrors(): Flow<T> = catch { e -> throw AppErrorException(e.toAppError()) }
