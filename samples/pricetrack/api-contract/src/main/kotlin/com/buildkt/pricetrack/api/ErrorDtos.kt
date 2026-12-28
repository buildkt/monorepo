package com.buildkt.pricetrack.api

import kotlinx.serialization.Serializable

/** The body of every error response. Branch on [code]; [message] is for logs, never for users. */
@Serializable
data class ErrorResponseDto(val code: String, val message: String)

/** Every [ErrorResponseDto.code] the API returns. */
object ErrorCodes {
    // Any endpoint
    const val BAD_REQUEST = "BAD_REQUEST"
    const val UNAUTHORIZED = "UNAUTHORIZED"
    const val FORBIDDEN = "FORBIDDEN"
    const val NOT_FOUND = "NOT_FOUND"
    const val CONFLICT = "CONFLICT"
    const val PAYLOAD_TOO_LARGE = "PAYLOAD_TOO_LARGE"
    const val UNSUPPORTED_MEDIA_TYPE = "UNSUPPORTED_MEDIA_TYPE"
    const val RATE_LIMITED = "RATE_LIMITED"
    const val INTERNAL = "INTERNAL"

    // Auth
    const val INVALID_EMAIL = "INVALID_EMAIL"
    const val WEAK_PASSWORD = "WEAK_PASSWORD"
    const val EMAIL_TAKEN = "EMAIL_TAKEN"
    const val INVALID_CREDENTIALS = "INVALID_CREDENTIALS"
    const val INVALID_REFRESH_TOKEN = "INVALID_REFRESH_TOKEN"
    const val EMAIL_NOT_VERIFIED = "EMAIL_NOT_VERIFIED"
    const val INVALID_EMAIL_TOKEN = "INVALID_EMAIL_TOKEN"
    const val INVALID_GOOGLE_TOKEN = "INVALID_GOOGLE_TOKEN"
    const val GOOGLE_SIGN_IN_DISABLED = "GOOGLE_SIGN_IN_DISABLED"

    // Prices
    const val UNKNOWN_PRODUCT = "UNKNOWN_PRODUCT"
    const val UNKNOWN_SUPERMARKET = "UNKNOWN_SUPERMARKET"

    // Sync
    /** The cursor is too old to say what was deleted since: start over without one. */
    const val SYNC_CURSOR_EXPIRED = "SYNC_CURSOR_EXPIRED"
}
