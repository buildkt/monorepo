package com.buildkt.pricetrack.domain

/**
 * Represent business and technical errors across the application.
 */
sealed interface AppError {

    /**
     * Errors related to authentication and credential management.
     */
    data class Auth(
        val type: AuthType,
        val message: String? = null
    ) : AppError

    enum class AuthType {
        NO_CREDENTIALS,
        CANCELLED,
        INTERRUPTED,
        UNKNOWN
    }

    sealed interface Data : AppError {
        /**
         * Errors related to network operations (API calls).
         */
        data class Network(
            val type: NetworkType,
            val code: Int? = null,
            val message: String? = null
        ) : Data

        enum class NetworkType {
            SERVICE_UNAVAILABLE, // 503
            CLIENT_ERROR,        // 4xx
            SERVER_ERROR,        // 5xx
            BAD_REQUEST,         // 400
            UNAUTHORIZED,        // 401
            FORBIDDEN,           // 403
            NOT_FOUND,           // 404
            CONFLICT,            // 409
            REQUEST_TIMEOUT,     // 408
            NO_INTERNET,         // Connectivity issues
            SERIALIZATION,       // Parsing errors
            UNKNOWN
        }

        /**
         * Errors related to local data operations (Room, DataStore).
         */
        data class Local(
            val type: LocalType,
            val message: String? = null
        ) : Data

        enum class LocalType {
            DISK_FULL,
            IO_ERROR,
            CONSTRAINT_VIOLATION,
            UNKNOWN
        }
    }

    /**
     * Errors related to business logic validation.
     */
    sealed interface ValidationError : AppError

    /**
     * Fallback for unexpected exceptions.
     */
    data class Unknown(val throwable: Throwable) : AppError
}

/**
 * Exception wrapper to propagate [AppError] through layers that rely on exceptions.
 */
class AppErrorException(val error: AppError) : RuntimeException(error.toString())
