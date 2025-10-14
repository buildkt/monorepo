package com.fabrik.mvi

abstract class Reducer<S, I> {

    fun reduce(state: S, intent: I): ReducerResult<S, I> {
        val result = state.reduce(intent)
        val sideEffect = sideEffect(state, intent)

        return ReducerResult(
            state = result,
            sideEffect = sideEffect
        )
    }

    abstract fun S.reduce(intent: I): S

    abstract fun sideEffect(state: S, intent: I): SideEffect<S, I>?
}

data class ReducerResult<S, I>(
    internal var state: S,
    internal var sideEffect: SideEffect<S, I>? = null,
)
