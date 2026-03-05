package com.buildkt.railguide.domain

sealed class ArticleError(open val message: String) {

    data class NetworkError(
        val type: Type,
        override val message: String = type.defaultMessage,
    ) : ArticleError(message) {

        enum class Type(val defaultMessage: String) {
            NO_INTERNET("No internet connection. Please check your network settings."),
            TIMEOUT("Request timed out. Please try again."),
            SERVER_ERROR("Server error. Please try again later."),
            UNKNOWN("A network error occurred."),
        }
    }

    data class RemoteError(
        val errorCode: String,
        val errorTitle: String,
        override val message: String,
    ) : ArticleError(message)

    data class UnknownError(
        override val message: String,
    ) : ArticleError(message)
}
