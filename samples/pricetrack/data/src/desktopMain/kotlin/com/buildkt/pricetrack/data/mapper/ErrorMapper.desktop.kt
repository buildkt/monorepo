package com.buildkt.pricetrack.data.mapper

import androidx.sqlite.SQLiteException
import com.buildkt.pricetrack.domain.AppError

/** The bundled SQLite throws one exception for everything, with SQLite's result code only in the message. */
internal actual fun Throwable.toPlatformAppError(): AppError? {
    if (this !is SQLiteException) return null
    val type = when (ResultCode.find(message.orEmpty())?.groupValues?.get(1)?.toInt()?.and(PRIMARY_CODE_MASK)) {
        SQLITE_FULL -> AppError.Data.LocalType.DISK_FULL
        SQLITE_CONSTRAINT -> AppError.Data.LocalType.CONSTRAINT_VIOLATION
        else -> AppError.Data.LocalType.IO_ERROR
    }
    return AppError.Data.Local(type = type, message = message)
}

private val ResultCode = Regex("Error code: (\\d+)")

/** The rest of a result code says more about the same error. */
private const val PRIMARY_CODE_MASK = 0xff
private const val SQLITE_FULL = 13
private const val SQLITE_CONSTRAINT = 19
