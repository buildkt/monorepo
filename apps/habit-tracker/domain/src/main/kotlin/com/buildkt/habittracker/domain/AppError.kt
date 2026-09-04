package com.buildkt.habittracker.domain

sealed interface AppError {
    sealed interface Data : AppError {
        data class Network(
            val type: NetworkType,
            val code: Int? = null,
            val message: String? = null
        ) : Data

        enum class NetworkType {
            SERVICE_UNAVAILABLE, CLIENT_ERROR, SERVER_ERROR, BAD_REQUEST,
            UNAUTHORIZED, FORBIDDEN, NOT_FOUND, CONFLICT, REQUEST_TIMEOUT,
            NO_INTERNET, SERIALIZATION, UNKNOWN
        }

        data class Local(
            val type: LocalType,
            val message: String? = null
        ) : Data

        enum class LocalType { DISK_FULL, IO_ERROR, CONSTRAINT_VIOLATION, UNKNOWN }
    }

    sealed interface ValidationError : AppError {
        data object EmptyName : ValidationError
        data object EmptyUnit : ValidationError
        data object InvalidColor : ValidationError
    }

    data class Unknown(val throwable: Throwable) : AppError
}

class AppErrorException(val error: AppError) : RuntimeException(error.toString())
