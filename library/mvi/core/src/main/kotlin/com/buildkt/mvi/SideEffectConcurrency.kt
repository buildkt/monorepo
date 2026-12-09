package com.buildkt.mvi

/**
 * How the state holder runs a side effect when the same intent type arrives again while an earlier run is still going.
 * Runs are grouped by the intent's class: `Search("a")` and `Search("b")` share a group, `Refresh` has its own.
 */
enum class SideEffectConcurrency {
    /** Every run starts immediately and they overlap. The default. */
    PARALLEL,

    /** A new run cancels the one in progress, e.g. search-as-you-type: only the latest query's result arrives. */
    LATEST,

    /** A new run is ignored while one is in progress, e.g. a "save" button tapped twice. */
    DROP,

    /** Runs wait for each other and execute one at a time, in the order their intents arrived. */
    QUEUE,
}

/** Implemented by side effects that carry a [SideEffectConcurrency] for the state holder to apply. */
internal interface ConcurrencyAware {
    val concurrency: SideEffectConcurrency
}

private class ConcurrentIntentSideEffect<S, in T, out I, out N>(
    private val delegate: IntentSideEffect<S, T, I, N>,
    override val concurrency: SideEffectConcurrency,
) : IntentSideEffect<S, T, I, N> by delegate,
    ConcurrencyAware

private class ConcurrentSideEffect<S, I, out N>(
    private val delegate: SideEffect<S, I, N>,
    override val concurrency: SideEffectConcurrency,
) : SideEffect<S, I, N> by delegate,
    ConcurrencyAware

/** Runs this side effect with the given [concurrency] strategy. */
fun <S, T, I, N> IntentSideEffect<S, T, I, N>.withConcurrency(
    concurrency: SideEffectConcurrency,
): IntentSideEffect<S, T, I, N> = ConcurrentIntentSideEffect(this, concurrency)

/** Runs this side effect with the given [concurrency] strategy. */
fun <S, I, N> SideEffect<S, I, N>.withConcurrency(concurrency: SideEffectConcurrency): SideEffect<S, I, N> =
    ConcurrentSideEffect(this, concurrency)

/** A new run cancels the one in progress for the same intent type. See [SideEffectConcurrency.LATEST]. */
fun <S, T, I, N> IntentSideEffect<S, T, I, N>.latest(): IntentSideEffect<S, T, I, N> =
    withConcurrency(SideEffectConcurrency.LATEST)

/** A new run is ignored while one is in progress for the same intent type. See [SideEffectConcurrency.DROP]. */
fun <S, T, I, N> IntentSideEffect<S, T, I, N>.dropWhileRunning(): IntentSideEffect<S, T, I, N> =
    withConcurrency(SideEffectConcurrency.DROP)

/** Runs for the same intent type execute one at a time, in arrival order. See [SideEffectConcurrency.QUEUE]. */
fun <S, T, I, N> IntentSideEffect<S, T, I, N>.queued(): IntentSideEffect<S, T, I, N> =
    withConcurrency(SideEffectConcurrency.QUEUE)

internal val IntentSideEffect<*, *, *, *>.concurrency: SideEffectConcurrency
    get() = (this as? ConcurrencyAware)?.concurrency ?: SideEffectConcurrency.PARALLEL
