package com.buildkt.mvi

import kotlinx.coroutines.flow.StateFlow

/**
 * Provides a high-level API for interacting with the time-travel debugging engine.
 *
 * This class acts as a facade, exposing debugging operations (like state restoration
 * and history inspection) without revealing the underlying implementation details of
 * the `StateHolder` or the MVI loop.
 *
 * **Warning**: This class is intended for **debug builds only**. Using it in production
 * may impact performance and security, as it allows arbitrary state mutations.
 *
 * @param State The type of the UI state.
 * @param Intent The type of the intents.
 * @param NavEvent The type of navigation events.
 */
class TimeTravelDebugger<State, Intent : Any, NavEvent>(
    private val stateHolder: DebuggableStateHolder<State, Intent, NavEvent>,
    private val timeTravelMiddleware: TimeTravelMiddleware<State, Intent>,
) {
    /**
     * Forces the UI state to a specific value.
     *
     * This method bypasses the normal MVI flow (Reducer and SideEffects) and directly
     * updates the state holder. It should be used with caution as it can lead to
     * inconsistent application logic if side effects are not expected.
     *
     * @param state The state to be applied.
     */
    fun restoreState(state: State) {
        stateHolder.restoreState(state)
    }

    /**
     * Reverts the UI to the state captured at a specific index in the history.
     *
     * @param index The 0-based index of the [StateSnapshot] to restore.
     * @return `true` if the state was found and successfully restored, `false` otherwise.
     */
    fun restoreStateFromHistory(
        index: Int
    ): Boolean = timeTravelMiddleware.restoreStateAt(index) { state -> restoreState(state) }

    /**
     * Replaces the current debug history with a new set of snapshots.
     *
     * This is typically used when restoring a debugging session from persistent storage
     * (e.g., after a process death or when loading a shared bug report).
     *
     * @param history The list of snapshots to load into the debugger.
     * @param setCurrentIndexToLast If `true`, the UI will automatically jump to the
     * latest state in the new history.
     * @return `true` if the history was valid and successfully loaded.
     */
    suspend fun loadHistory(
        history: List<StateSnapshot<State, Intent>>,
        setCurrentIndexToLast: Boolean = false,
    ): Boolean = timeTravelMiddleware.loadHistory(history, setCurrentIndexToLast)

    fun getHistoryStateFlow(): StateFlow<List<StateSnapshot<State, Intent>>> = timeTravelMiddleware.history

    fun getCurrentIndexStateFlow(): StateFlow<Int> = timeTravelMiddleware.currentHistoryIndex
}

/**
 * A high-level feature configuration for time-travel debugging.
 * This class provides a DSL-friendly API for configuring time-travel debugging
 * and automatically wires up the middleware and persistence.
 *
 * **Usage Example:**
 * ```
 * timeTravel {
 *     enable = true
 *     maxHistorySize = 100
 *     persistence = InMemoryTimeTravelPersistence()
 *     enableTimeTravelOverlayUi = true
 * }
 * ```
 *
 * @param S The type of the state.
 * @param I The type of the intent.
 */
class TimeTravelDebuggerConfig<S, I> {
    /**
     * Whether time-travel debugging is enabled. Defaults to false.
     */
    var enable: Boolean = false

    /**
     * Whether to enable the time-travel overlay UI. Defaults to true.
     * Note: If enable is false this option is ignored.
     */
    var enableTimeTravelOverlayUi: Boolean = true

    /**
     * Preloaded state snapshots to inject into the history. Defaults to empty list.
     */
    var preloadedStates: List<StateSnapshot<S, I>> = emptyList()

    /**
     * Maximum number of state snapshots to keep in history. Defaults to 100.
     */
    var maxHistorySize: Int = 100

    /**
     * Storage implementation for persisting and loading state history.
     * Default is in-memory only; pass the same instance to the ViewModel constructor
     * for save-on-clear persistence. Defaults to [InMemoryStateHistoryStorage].
     *
     * **Note**: The history is automatically saved/loaded by the time-travel overlay UI
     * if enabled. Custom implementations should handle serialization of state and intent types.
     */
    var stateHistoryStorage: StateHistoryStorage<S, I> = InMemoryStateHistoryStorage()

    /**
     * Optional callback invoked when replay fails (e.g. host can log the error).
     */
    var onReplayError: ((Throwable) -> Unit)? = null

    /**
     * Optional callback invoked when history size crosses 80% of [maxHistorySize] or when at limit.
     * Invoked at most once per crossing (so at most twice total: once at 80%, once at 100%).
     * Use for monitoring and logging memory pressure.
     */
    var onHistorySizeWarning: ((currentSize: Int, maxSize: Int) -> Unit)? = null

    /**
     * Creates a [TimeTravelMiddleware] instance based on this feature's configuration.
     * The middleware will be configured with the persistence if provided.
     *
     * @return A configured [TimeTravelMiddleware] instance.
     */
    fun createMiddleware(): TimeTravelMiddleware<S, I> =
        TimeTravelMiddleware(
            enable = enable,
            maxHistorySize = maxHistorySize,
            preloadedStates = preloadedStates,
            onReplayError = onReplayError,
            onHistorySizeWarning = onHistorySizeWarning,
        )
}
