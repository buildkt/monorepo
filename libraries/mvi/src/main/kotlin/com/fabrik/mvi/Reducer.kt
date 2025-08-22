package com.fabrik.mvi

fun interface Reducer<S, I> {

    fun reduce(state: S, intent: I): ReducerResult<S, I>
}

data class ReducerResult<S, I>(
    var state: S,
    var sideEffect: SideEffect<S, I>? = null,
)


fun<S, I>  S.toReducerResult(sideEffect: SideEffect<S, I>? = null): ReducerResult<S, I> = ReducerResult(
    state = this,
    sideEffect = sideEffect
)
