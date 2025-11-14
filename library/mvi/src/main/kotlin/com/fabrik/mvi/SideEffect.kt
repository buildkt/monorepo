package com.fabrik.mvi

import kotlinx.coroutines.flow.Flow
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.contract

sealed class SideEffect<S, I> {

    internal abstract val isObservable: Boolean

    internal abstract suspend operator fun invoke(state: S): I?

    internal abstract fun observe(state: S): Flow<I>

    abstract class OneShotSideEffect<S, I> internal constructor() : SideEffect<S, I>() {

        override val isObservable: Boolean = false

        abstract override suspend fun invoke(state: S): I?

        override fun observe(state: S): Flow<I> {
            error("One shot side effect is not observable")
        }
    }

    abstract class ObservableSideEffect<S, I> internal constructor() : SideEffect<S, I>() {

        override val isObservable: Boolean = true

        override suspend fun invoke(state: S): I? {
            error("One shot side effect is not observable")
        }

        abstract override fun observe(state: S): Flow<I>
    }

    class NavigationSideEffect<S, I> internal constructor(
        val navigationEvent: NavigationEvent
    ): SideEffect<S, I>() {

        constructor(route: String): this(NavigationEvent.Route(route))

        override val isObservable: Boolean = false

        override suspend fun invoke(state: S): I? {
            error("Navigation side effect is not executable")
        }

        override fun observe(state: S): Flow<I> {
            error("Navigation side effect is not observable")
        }
    }
}

fun <S, I> NavigationSideEffect(route: String) = SideEffect.NavigationSideEffect<S,I>(route)

fun <S, I> PopBack() = SideEffect.NavigationSideEffect<S,I>(NavigationEvent.PopBack)

fun <S, I, R> PopNavigationSideEffect(key: String, result: R) = SideEffect.NavigationSideEffect<S,I>(
    NavigationEvent.PopWithResult(key = key, result = result)
)

fun <S, I> SideEffect(block: suspend (S) -> I?) = object : SideEffect.OneShotSideEffect<S, I>() {

    override suspend fun invoke(state: S): I? = block(state)

}

fun <S,I> ObservableSideEffect(block: (S) -> Flow<I>) = object : SideEffect.ObservableSideEffect<S, I>() {

    override fun observe(state: S): Flow<I> = block(state)
}

@OptIn(ExperimentalContracts::class)
internal fun SideEffect<*, *>.isNavigation(): Boolean {
    contract {
        returns(true) implies (this@isNavigation is SideEffect.NavigationSideEffect<*, *>)
    }
    return this is SideEffect.NavigationSideEffect
}