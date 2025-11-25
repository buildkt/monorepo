package com.fabrik.mvi

interface SideEffects<S, I> {

    operator fun get(intent: I): SideEffect<S, I>?
}
