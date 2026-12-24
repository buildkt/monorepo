package com.buildkt.backend.core

import io.ktor.http.HttpStatusCode
import kotlinx.serialization.Serializable

/**
 * An error the API reports to its client: the HTTP [status] and a stable, machine-readable [code].
 *
 * Throw it from services and routes; [installBackendCore]'s status pages turn it into an [ErrorBody] response.
 * Clients branch on [code], never on [message], which is for logs and developers only.
 */
class ApiException(val status: HttpStatusCode, val code: String, override val message: String,) :
    RuntimeException(message) {

    companion object {
        fun badRequest(message: String, code: String = CommonErrorCodes.BAD_REQUEST) =
            ApiException(HttpStatusCode.BadRequest, code, message)

        fun unauthorized(message: String, code: String = CommonErrorCodes.UNAUTHORIZED) =
            ApiException(HttpStatusCode.Unauthorized, code, message)

        fun forbidden(message: String, code: String = CommonErrorCodes.FORBIDDEN) =
            ApiException(HttpStatusCode.Forbidden, code, message)

        fun notFound(message: String, code: String = CommonErrorCodes.NOT_FOUND) =
            ApiException(HttpStatusCode.NotFound, code, message)

        fun conflict(message: String, code: String = CommonErrorCodes.CONFLICT) =
            ApiException(HttpStatusCode.Conflict, code, message)
    }
}

/** The body of every error response. */
@Serializable
data class ErrorBody(val code: String, val message: String)

/** Error codes every backend shares. Apps add their own next to these (see their API contract). */
object CommonErrorCodes {
    const val BAD_REQUEST = "BAD_REQUEST"
    const val UNAUTHORIZED = "UNAUTHORIZED"
    const val FORBIDDEN = "FORBIDDEN"
    const val NOT_FOUND = "NOT_FOUND"
    const val CONFLICT = "CONFLICT"
    const val PAYLOAD_TOO_LARGE = "PAYLOAD_TOO_LARGE"
    const val UNSUPPORTED_MEDIA_TYPE = "UNSUPPORTED_MEDIA_TYPE"
    const val RATE_LIMITED = "RATE_LIMITED"
    const val INTERNAL = "INTERNAL"
}
