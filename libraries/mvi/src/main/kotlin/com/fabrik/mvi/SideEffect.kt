package com.fabrik.mvi

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow

sealed interface SideEffect<S, I> {

    val isObservable: Boolean

    suspend operator fun invoke(state: S): I?

    fun observe(state: S): Flow<I>

    abstract class OneShotSideEffect<S, I> internal constructor() : SideEffect<S, I> {

        override val isObservable: Boolean = false

        abstract override suspend fun invoke(state: S): I?

        override fun observe(state: S): Flow<I> {
            error("One shot side effect is not observable")
        }
    }

    abstract class ObservableSideEffect<S, I> internal constructor() : SideEffect<S, I> {

        override val isObservable: Boolean = true

        override suspend fun invoke(state: S): I? {
            error("One shot side effect is not observable")
        }

        abstract override fun observe(state: S): Flow<I>
    }
}

fun <S, I> SideEffect(block: suspend (S) -> I?) = object : SideEffect.OneShotSideEffect<S, I>() {

    override suspend fun invoke(state: S): I? = block(state)

}

fun <S,I> ObservableSideEffect(block: (S) -> Flow<I>) = object : SideEffect.ObservableSideEffect<S, I>() {

    override fun observe(state: S): Flow<I> = block(state)
}
