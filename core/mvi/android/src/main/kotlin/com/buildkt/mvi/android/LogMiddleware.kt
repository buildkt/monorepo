package com.buildkt.mvi.android

import android.util.Log
import com.buildkt.mvi.Middleware
import com.buildkt.mvi.SideEffect

/**
 * A concrete [Middleware] implementation that logs the MVI event stream to Android's Logcat.
 *
 * * @param tag The Logcat tag to use for all log messages.
 */
class LogMiddleware<S, I>(
    private val tag: String = "buildkt",
) : Middleware<S, I> {
    override suspend fun onIntent(intent: I) {
        Log.d(tag, "Intent -> $intent")
    }

    override suspend fun onStateReduced(
        newState: S,
        intent: I,
    ) {
        Log.d(tag, "State Reduced -> $newState")
    }

    override suspend fun onSideEffect(
        sideEffect: SideEffect<S, I>,
        intent: I,
    ) {
        Log.d(tag, "Executing Side Effect -> $sideEffect for intent: $intent")
    }
}
