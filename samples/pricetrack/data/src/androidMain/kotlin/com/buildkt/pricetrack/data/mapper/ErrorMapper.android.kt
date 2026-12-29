package com.buildkt.pricetrack.data.mapper

import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteException
import android.database.sqlite.SQLiteFullException
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialInterruptedException
import androidx.credentials.exceptions.GetCredentialUnknownException
import androidx.credentials.exceptions.NoCredentialException
import com.buildkt.pricetrack.domain.AppError

internal actual fun Throwable.toPlatformAppError(): AppError? = when (this) {
    is SQLiteFullException -> AppError.Data.Local(type = AppError.Data.LocalType.DISK_FULL, message = message)
    is SQLiteConstraintException ->
        AppError.Data.Local(type = AppError.Data.LocalType.CONSTRAINT_VIOLATION, message = message)
    is SQLiteException -> AppError.Data.Local(type = AppError.Data.LocalType.IO_ERROR, message = message)
    is NoCredentialException -> AppError.Auth(type = AppError.AuthType.NO_CREDENTIALS, message = message)
    is GetCredentialCancellationException -> AppError.Auth(type = AppError.AuthType.CANCELLED, message = message)
    is GetCredentialInterruptedException -> AppError.Auth(type = AppError.AuthType.INTERRUPTED, message = message)
    is GetCredentialUnknownException -> AppError.Auth(type = AppError.AuthType.UNKNOWN, message = message)
    else -> null
}
