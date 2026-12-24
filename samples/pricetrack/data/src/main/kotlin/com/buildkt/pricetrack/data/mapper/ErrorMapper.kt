package com.buildkt.pricetrack.data.mapper

import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteException
import android.database.sqlite.SQLiteFullException
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialInterruptedException
import androidx.credentials.exceptions.GetCredentialUnknownException
import androidx.credentials.exceptions.NoCredentialException
import com.buildkt.pricetrack.api.ErrorCodes
import com.buildkt.pricetrack.api.ErrorResponseDto
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.AppErrorException
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.RedirectResponseException
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.statement.bodyAsText
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/**
 * Maps various data layer exceptions to [AppError].
 */
fun Throwable.toAppError(): AppError = when (this) {
    is ResponseException -> {
        val type = when (this) {
            is ClientRequestException -> when (response.status.value) {
                400 -> AppError.Data.NetworkType.BAD_REQUEST
                // Includes a wrong email or password at login (error code INVALID_CREDENTIALS)
                401 -> AppError.Data.NetworkType.UNAUTHORIZED
                403 -> AppError.Data.NetworkType.FORBIDDEN
                404 -> AppError.Data.NetworkType.NOT_FOUND
                409 -> AppError.Data.NetworkType.CONFLICT
                408 -> AppError.Data.NetworkType.REQUEST_TIMEOUT
                else -> AppError.Data.NetworkType.CLIENT_ERROR
            }
            is ServerResponseException -> when (response.status.value) {
                503 -> AppError.Data.NetworkType.SERVICE_UNAVAILABLE
                else -> AppError.Data.NetworkType.SERVER_ERROR
            }
            is RedirectResponseException -> AppError.Data.NetworkType.UNKNOWN
            else -> AppError.Data.NetworkType.UNKNOWN
        }
        AppError.Data.Network(
            type = type,
            code = response.status.value,
            message = message
        )
    }
    is SocketTimeoutException -> {
        AppError.Data.Network(type = AppError.Data.NetworkType.REQUEST_TIMEOUT, message = message)
    }
    is SerializationException -> {
        AppError.Data.Network(type = AppError.Data.NetworkType.SERIALIZATION, message = message)
    }
    is IOException, is UnknownHostException, is ConnectException -> {
        AppError.Data.Network(type = AppError.Data.NetworkType.NO_INTERNET, message = message)
    }
    is SQLiteFullException -> {
        AppError.Data.Local(type = AppError.Data.LocalType.DISK_FULL, message = message)
    }
    is SQLiteConstraintException -> {
        AppError.Data.Local(type = AppError.Data.LocalType.CONSTRAINT_VIOLATION, message = message)
    }
    is SQLiteException -> {
        AppError.Data.Local(type = AppError.Data.LocalType.IO_ERROR, message = message)
    }
    is NoCredentialException -> {
        AppError.Auth(type = AppError.AuthType.NO_CREDENTIALS, message = message)
    }
    is GetCredentialCancellationException -> {
        AppError.Auth(type = AppError.AuthType.CANCELLED, message = message)
    }
    is GetCredentialInterruptedException -> {
        AppError.Auth(type = AppError.AuthType.INTERRUPTED, message = message)
    }
    is GetCredentialUnknownException -> {
        AppError.Auth(type = AppError.AuthType.UNKNOWN, message = message)
    }
    else -> AppError.Unknown(this)
}

/**
 * Executes a block and wraps any [Exception] into an [AppErrorException] with a mapped [AppError].
 */
suspend fun <T> runDataCatching(block: suspend () -> T): T = try {
    block()
} catch (e: Exception) {
    if (e is CancellationException) throw e
    if (e is AppErrorException) throw e
    throw AppErrorException((e as? ResponseException)?.toAuthError() ?: e.toAppError())
}

/** The auth errors the server tells apart by code, or `null` for any other response. */
private suspend fun ResponseException.toAuthError(): AppError? {
    val code = try {
        ErrorJson.decodeFromString<ErrorResponseDto>(response.bodyAsText()).code
    } catch (_: SerializationException) {
        return null // Not from our API, such as a proxy's error page
    }
    val type = when (code) {
        ErrorCodes.EMAIL_NOT_VERIFIED -> AppError.AuthType.EMAIL_NOT_VERIFIED
        ErrorCodes.INVALID_EMAIL_TOKEN -> AppError.AuthType.LINK_EXPIRED
        ErrorCodes.INVALID_GOOGLE_TOKEN, ErrorCodes.GOOGLE_SIGN_IN_DISABLED -> AppError.AuthType.GOOGLE_SIGN_IN_FAILED
        else -> return null
    }
    return AppError.Auth(type = type)
}

private val ErrorJson = Json { ignoreUnknownKeys = true }
