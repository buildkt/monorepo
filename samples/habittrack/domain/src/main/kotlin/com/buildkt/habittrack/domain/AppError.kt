package com.buildkt.habittrack.domain

/** Business and technical errors across the application. */
sealed interface AppError {

    /** Errors of local data operations (Room, DataStore). */
    data class Local(val type: LocalType, val message: String? = null) : AppError

    enum class LocalType {
        DISK_FULL,
        IO_ERROR,
        CONSTRAINT_VIOLATION,
        NOT_FOUND, // The record doesn't exist, or was deleted
    }

    /** Errors of business rules. */
    enum class ValidationError : AppError {
        EmptyName,
        GoalNotPositive,
        AmountNotPositive,

        /** A habit with entries can't change type: its past amounts would lose their meaning. */
        TypeLocked,
    }

    /** Fallback for unexpected exceptions. */
    data class Unknown(val throwable: Throwable) : AppError
}

/** Exception wrapper to propagate [AppError] through layers that rely on exceptions. */
class AppErrorException(val error: AppError) : RuntimeException(error.toString())

/** The [AppError] this exception carries, or [AppError.Unknown]. */
fun Throwable.toAppError(): AppError = (this as? AppErrorException)?.error ?: AppError.Unknown(this)
