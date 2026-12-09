package com.buildkt.mvi

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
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
     * A hot [kotlinx.coroutines.flow.Flow] that emits one-shot navigation events.
     * It is designed to be collected by a UI coordinator responsible for navigation to ensure
     * that events are consumed exactly once and not re-played on configuration changes.
     */
    val navigationEvents: SharedFlow<NavEvent>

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
    private val sideEffects: SideEffectMap<State, Intent>,
    private val middlewares: List<Middleware<State, Intent>> = emptyList(),
    private val coroutineScope: CoroutineScope,
) : DebuggableStateHolder<State, Intent, NavEvent> {
    /**
     * A hot flow for emitting one-shot navigation events.
     *
     * Using a [MutableSharedFlow] ensures that navigation events are delivered once and are not
     * re-emitted on configuration changes (e.g., screen rotation), preventing duplicate
     * navigation actions. It is designed to be collected by a UI-level coordinator.
     */
    private val _navigationEvents =
        MutableSharedFlow<NavEvent>(
            extraBufferCapacity = 1,
            onBufferOverflow = BufferOverflow.DROP_OLDEST,
        )
    override val navigationEvents: SharedFlow<NavEvent> = _navigationEvents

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
        // Side effects run concurrently so a slow one never holds up the reduction of later intents.
        coroutineScope.launch { runSideEffect(sideEffect, stateAtTimeOfReduction, intent) }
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

    private suspend fun runSideEffect(sideEffect: SideEffect<State, Intent>, state: State, intent: Intent) {
        middlewares.forEach { it.onSideEffect(sideEffect, intent) }
        val result = sideEffect(state, intent)
        middlewares.forEach { it.onSideEffectResult(result, intent) }

        @Suppress("UNCHECKED_CAST")
        when (result) {
            is SideEffectResult.NewIntent -> onIntent(intent = result.intent)
            is SideEffectResult.NewIntents -> result.intents.collect(collector = ::onIntent)
            is SideEffectResult.Navigation -> _navigationEvents.emit(
                value = result.event as? NavEvent ?: return
            )
            is SideEffectResult.Combined -> {
                result.navigation?.let { navEvent ->
                    _navigationEvents.emit(value = navEvent as? NavEvent ?: return@let)
                }
                result.intents?.collect(collector = ::onIntent)
            }
            is SideEffectResult.NoOp -> { /* Do nothing */ }
        }
    }
}
