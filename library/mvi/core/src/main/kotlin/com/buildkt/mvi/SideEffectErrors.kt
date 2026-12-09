package com.buildkt.mvi

import kotlin.coroutines.cancellation.CancellationException

/**
 * Recovers from exceptions that side effects don't catch themselves.
 *
 * A [Middleware] implementing this interface opts the state holder into handling them: instead of crashing the
 * coroutine scope (on Android, the app), the holder calls [recover] and dispatches the intent it returns,
 * if any. Without such a middleware, an uncaught exception is rethrown, as before. Every middleware is still told
 * about the error through [Middleware.onSideEffectError] first, for logging or crash reporting.
 *
 * Cancellation is never an error: a [CancellationException] always propagates.
 *
 * @param I The type of the screen's intents.
 */
fun interface SideEffectErrorHandler<I> {
    /**
     * @param error The exception the side effect threw.
     * @param intent The intent that triggered the side effect.
     * @return An intent to dispatch, e.g. one that shows an error message, or `null` to only swallow the error.
     */
    fun recover(error: Throwable, intent: I): I?
}

/**
 * A middleware that handles side-effect errors with [handler], for the navigation DSL's `middlewares` list:
 * ```kotlin
 * middlewares += sideEffectErrorHandler { _, _ -> ProfileIntent.ShowGenericError }
 * ```
 */
fun <S, I> sideEffectErrorHandler(handler: (error: Throwable, intent: I) -> I?): Middleware<S, I> =
    object : Middleware<S, I>(), SideEffectErrorHandler<I> {
        override fun recover(error: Throwable, intent: I): I? = handler(error, intent)
    }

/**
 * Like [runCatching], but rethrows [CancellationException] so that cancelling a side effect (for example by
 * [SideEffectConcurrency.LATEST], or by the screen closing) is never mistaken for a failure.
 */
inline fun <T> runCatchingCancellable(block: () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        Result.failure(e)
    }
