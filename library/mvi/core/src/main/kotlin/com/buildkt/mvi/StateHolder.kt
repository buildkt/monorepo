package com.buildkt.mvi

import kotlin.coroutines.cancellation.CancellationException
import kotlin.reflect.KClass
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * Defines the public contract for a platform-agnostic MVI state container.
 *
 * A `StateHolder` is responsible for managing UI state, processing intents, and emitting one-shot
 * events for navigation or transient UI updates. It serves as the single source of truth for a
 * given screen or feature, abstracting the underlying MVI implementation details from the UI layer.
 *
 * This interface is designed to be implemented by platform-specific holders (like an Android
 * `ViewModel`) or pure Kotlin containers, providing a consistent API across different environments.
 *
 * @param State The type representing the UI state.
 * @param Intent The type representing user actions or events from the UI.
 * @param NavEvent The type representing one-shot navigation commands.
 */
interface StateHolder<State, Intent, NavEvent> {
    /**
     * One-shot navigation events, to be collected by the single UI coordinator responsible for navigation.
     * Each event is delivered exactly once. Events emitted while nobody collects (during a configuration change,
     * or while the app is in the background) are buffered and delivered to the next collector, not dropped.
     */
    val navigationEvents: Flow<NavEvent>

    /**
     * The single source of truth for the UI state, represented as a hot [StateFlow].
     * The UI layer should observe this flow to reactively update itself based on the latest state.
     */
    val uiState: StateFlow<State>

    /**
     * The entry point for dispatching an [Intent] from the UI to the state holder.
     * All user actions and UI-triggered events should be sent through this function to be
     * processed by the MVI loop.
     *
     * @param intent The intent to be processed.
     */
    fun onIntent(intent: Intent)
}

/**
 * Interface that extends [StateHolder] with debug-only state restoration capabilities.
 * This interface is should only be used by debug infrastructure such as time-travel debugging.
 *
 * **Warning**: This interface and its methods should only be used in debug builds and for debugging purposes.
 * Direct state mutation bypasses the normal MVI flow (reducer and side effects) and can lead to
 * inconsistent application state.
 *
 * @param State The type representing the UI state.
 * @param Intent The type representing user actions or events from the UI.
 * @param NavEvent The type representing one-shot navigation commands.
 */
interface DebuggableStateHolder<State, Intent, NavEvent> : StateHolder<State, Intent, NavEvent> {
    /**
     * Restores the state to a specific value. This is intended for debugging purposes only,
     * such as time-travel debugging. It bypasses the normal MVI flow (reducer and side effects).
     *
     * **Warning**: This method should only be used in debug builds and for debugging purposes.
     * Restoring state directly can lead to inconsistent application state if side effects
     * or other state-dependent logic is not properly handled.
     *
     * **Thread Safety:**
     * - This method is thread-safe and can be called from any thread
     * - State updates are atomic via MutableStateFlow
     * - However, calling this while [onIntent] is processing may cause race conditions
     *   in the MVI flow. It's recommended to call this when the MVI loop is idle.
     *
     * @param state The state to restore.
     */
    fun restoreState(state: State)
}

/**
 * The default, platform-agnostic implementation of the [StateHolder] interface.
 *
 * It orchestrates the entire MVI loop in a predictable sequence:
 * 1.  **Intent Reception**: Receives an `Intent` via [onIntent].
 * 2.  **Middleware (Pre-process)**: Invokes `onIntent` on all registered [Middleware]s.
 * 3.  **State Reduction**: Calls the [Reducer] to calculate the next state based on the current state and intent.
 * 4.  **Middleware (Post-reduction)**: Invokes `onStateReduced` on all middlewares.
 * 5.  **State Update**: Publishes the new state to the [uiState] flow.
 * 6.  **Side Effect Execution**: If a [SideEffect] is mapped to the intent in the [SideEffectMap]:
 *     a. Invokes `onSideEffect` on all middlewares.
 *     b. Executes the [SideEffect] asynchronously.
 *     c. Invokes `onSideEffectResult` on all middlewares with the outcome.
 *     d. Processes the [SideEffectResult] (e.g., dispatching new intents or navigation events).
 *
 * ### Ordering and atomicity
 * Steps 2–5 run on a single consumer coroutine that takes intents from a queue, so intents are reduced one at a
 * time and in the order [onIntent] was called, on any dispatcher. That includes intents dispatched by side effects,
 * which join the back of the queue. Each reduction is applied atomically to [uiState]. Side effects (step 6) run in
 * their own coroutines, so they may complete in any order. Each one receives the state from *before* its intent was
 * reduced.
 *
 * This class is pure Kotlin and depends on an external [CoroutineScope], making it fully
 * portable across different platforms (Android, Desktop, etc.) and easily testable. The holder keeps a coroutine
 * running in that scope for as long as the scope is active. In tests, pass `backgroundScope` rather than
 * `runTest`'s own scope.
 *
 * @param State The type representing the screen's UI state.
 * @param Intent The type representing user actions or events.
 * @param NavEvent The type representing one-shot navigation commands.
 * @param initialState The initial value for the UI state.
 * @param reducer The pure function responsible for state transitions.
 * @param sideEffects The mapping of intents to their asynchronous side effects.
 * @param middlewares A list of observers for monitoring and intercepting the MVI loop.
 * @param coroutineScope The scope in which all state updates and side effects are managed.
 */
class DefaultStateHolder<State, Intent : Any, NavEvent>(
    initialState: State,
    private val reducer: Reducer<State, Intent>,
    private val sideEffects: SideEffectMap<State, Intent, NavEvent>,
    private val middlewares: List<Middleware<State, Intent>> = emptyList(),
    private val coroutineScope: CoroutineScope,
) : DebuggableStateHolder<State, Intent, NavEvent> {
    /**
     * One-shot navigation events. A buffered [Channel] keeps events emitted while the UI isn't collecting (a
     * configuration change, the app in the background) until the next collector arrives, and delivers each event
     * once, so a navigation is never lost or replayed.
     */
    private val _navigationEvents = Channel<NavEvent>(capacity = Channel.BUFFERED)
    override val navigationEvents: Flow<NavEvent> = _navigationEvents.receiveAsFlow()

    /**
     * The single source of truth for the screen's UI state.
     *
     * Using a [MutableStateFlow], it allows the UI to observe state changes reactively
     * and always have access to the latest state.
     */
    private val _uiState = MutableStateFlow(value = initialState)
    override val uiState: StateFlow<State> = _uiState

    init {
        coroutineScope.launch {
            middlewares
                .filterIsInstance<InitializableMiddleware<State, Intent>>()
                .forEach { it.initialize(initialState) }
        }
    }

    /**
     * Intents waiting to be reduced, in the order [onIntent] received them. Unlimited, so [onIntent]
     * never suspends or drops an intent.
     */
    private val intents = Channel<Intent>(capacity = Channel.UNLIMITED)

    init {
        // The single consumer: reductions run one at a time, in arrival order, whatever the dispatcher.
        coroutineScope.launch {
            for (intent in intents) process(intent)
        }
    }

    override fun restoreState(state: State) {
        _uiState.value = state
    }

    override fun onIntent(intent: Intent) {
        intents.trySend(element = intent)
    }

    private suspend fun process(intent: Intent) {
        middlewares.forEach { it.onIntent(intent) }
        val (stateAtTimeOfReduction, newUiState) = reduce(intent)
        middlewares.forEach { it.onStateReduced(newUiState, intent) }

        val sideEffect = sideEffects[intent] ?: return
        // Side effects run in their own coroutines so a slow one never holds up the reduction of later intents.
        launchSideEffect(intent::class, sideEffect.concurrency) {
            runSideEffect(sideEffect, stateAtTimeOfReduction, intent)
        }
    }

    /**
     * Per intent type, the latest side-effect run ([SideEffectConcurrency.LATEST], [SideEffectConcurrency.DROP]) or
     * the queue of pending runs ([SideEffectConcurrency.QUEUE]). Only touched from the intent consumer coroutine.
     */
    private val runningSideEffects = mutableMapOf<KClass<*>, Job>()
    private val queuedSideEffects = mutableMapOf<KClass<*>, Channel<suspend () -> Unit>>()

    private fun launchSideEffect(key: KClass<*>, concurrency: SideEffectConcurrency, run: suspend () -> Unit) {
        when (concurrency) {
            SideEffectConcurrency.PARALLEL -> coroutineScope.launch { run() }
            SideEffectConcurrency.LATEST -> {
                runningSideEffects[key]?.cancel()
                runningSideEffects[key] = coroutineScope.launch { run() }
            }
            SideEffectConcurrency.DROP -> {
                if (runningSideEffects[key]?.isActive == true) return
                runningSideEffects[key] = coroutineScope.launch { run() }
            }
            SideEffectConcurrency.QUEUE -> {
                val queue = queuedSideEffects.getOrPut(key) {
                    Channel<suspend () -> Unit>(capacity = Channel.UNLIMITED).also { queue ->
                        coroutineScope.launch { for (queued in queue) queued() }
                    }
                }
                queue.trySend(element = run)
            }
        }
    }

    /**
     * Applies the reducer atomically: if [restoreState] replaced the state in the meantime, the reducer runs again on
     * the restored state instead of overwriting it. Returns the state before and after the reduction.
     */
    private fun reduce(intent: Intent): Pair<State, State> {
        while (true) {
            val previous = _uiState.value
            val next = reducer.reduce(previous, intent)
            if (_uiState.compareAndSet(expect = previous, update = next)) return previous to next
        }
    }

    private suspend fun runSideEffect(sideEffect: SideEffect<State, Intent, NavEvent>, state: State, intent: Intent) {
        try {
            middlewares.forEach { it.onSideEffect(sideEffect, intent) }
            val result = sideEffect(state, intent)
            middlewares.forEach { it.onSideEffectResult(result, intent) }
            dispatch(result)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            handleSideEffectError(error = e, intent = intent)
        }
    }

    /**
     * Tells every middleware about [error], then lets the [SideEffectErrorHandler] middlewares recover from it. With
     * none registered the error is rethrown into [coroutineScope], as before error handlers existed.
     */
    private suspend fun handleSideEffectError(error: Throwable, intent: Intent) {
        middlewares.forEach { it.onSideEffectError(error, intent) }

        @Suppress("UNCHECKED_CAST")
        val handlers = middlewares.filterIsInstance<SideEffectErrorHandler<*>>() as List<SideEffectErrorHandler<Intent>>
        if (handlers.isEmpty()) throw error
        handlers.forEach { handler -> handler.recover(error, intent)?.let(::onIntent) }
    }

    private suspend fun dispatch(result: SideEffectResult<Intent, NavEvent>) {
        when (result) {
            is SideEffectResult.NewIntent -> onIntent(intent = result.intent)
            is SideEffectResult.NewIntents -> result.intents.collect(collector = ::onIntent)
            is SideEffectResult.Navigation -> _navigationEvents.send(element = result.event)
            is SideEffectResult.Combined -> {
                result.navigation?.let { _navigationEvents.send(element = it) }
                result.intents?.collect(collector = ::onIntent)
            }
            is SideEffectResult.NoOp -> { /* Do nothing */ }
        }
    }
}
