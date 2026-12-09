package com.buildkt.mvi.android

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildkt.mvi.DefaultStateHolder
import com.buildkt.mvi.Middleware
import com.buildkt.mvi.Reducer
import com.buildkt.mvi.SideEffectMap
import com.buildkt.mvi.StateHistoryStorage
import com.buildkt.mvi.StateHolder
import com.buildkt.mvi.StateStream
import com.buildkt.mvi.TimeTravelDebugger
import com.buildkt.mvi.TimeTravelMiddleware
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * The Android implementation of the MVI engine, integrated with the `androidx.lifecycle.ViewModel`.
 *
 * This class acts as the bridge between the platform-agnostic `mvi-core` and the Android
 * lifecycle. It manages the `StateHolder`, handles configuration changes, and provides
 * best-effort persistence for time-travel history.
 *
 * ### Code Generation:
 * In a BuildKt MVI project, you typically do **not** subclass this manually. Instead,
 * the KSP annotation processor generates a specialized `ViewModel` for every `@MviScreen`,
 * wiring in the initial state, reducer, and side effects automatically.
 *
 * @param State The type representing the screen's UI state.
 * @param Intent The type representing user actions.
 * @param initialState The starting value of the UI state.
 * @param reducer The pure function responsible for state transitions.
 * @param sideEffects The mapping of intents to asynchronous business logic.
 * @param middlewares A list of observers (e.g., logging, time-travel) to intercept the loop.
 * @param stateHistoryStorage Optional storage for persisting time-travel history across process death. History is
 *   saved when the ViewModel is cleared, if a [persistenceScope] is given too.
 * @param onPersistenceError Optional callback invoked if history persistence fails.
 * @param persistenceScope Scope that saves the history when the ViewModel is cleared. It must outlive the ViewModel,
 *   since `viewModelScope` is already cancelled by then, and its dispatcher should suit the storage's I/O: with
 *   Hilt, inject the app's `@ApplicationScope` scope. The ViewModel never cancels it, as the caller owns it.
 */
abstract class ViewModel<State, Intent : Any>(
    initialState: State,
    reducer: Reducer<State, Intent>,
    sideEffects: SideEffectMap<State, Intent, NavigationEvent>,
    private val middlewares: List<Middleware<State, Intent>> = emptyList(),
    private val stateHistoryStorage: StateHistoryStorage<State, Intent>? = null,
    private val onPersistenceError: ((Throwable) -> Unit)? = null,
    private val persistenceScope: CoroutineScope? = null,
) : ViewModel(),
    StateHolder<State, Intent, NavigationEvent> {
    private val stateHolder =
        DefaultStateHolder<State, Intent, NavigationEvent>(
            initialState = initialState,
            reducer = reducer,
            middlewares = middlewares,
            sideEffects = sideEffects,
            coroutineScope = viewModelScope
        )

    override val navigationEvents: Flow<NavigationEvent> = stateHolder.navigationEvents
    override val uiState: StateFlow<State> = stateHolder.uiState

    override fun onIntent(intent: Intent) {
        stateHolder.onIntent(intent)
    }

    private val streams = mutableMapOf<String, Flow<*>>()

    /**
     * The flow [stream] opens from this screen's state, opened on the first call for [key] and returned again for it
     * afterwards, so a recomposition or configuration change keeps the same (cached) stream. Generated navigation
     * code calls this for every `@MviStream` Pane parameter, with the parameter's name as [key].
     */
    @Suppress("UNCHECKED_CAST") // Every key is only ever opened with the one stream type the Pane declares for it
    fun <T> stream(key: String, stream: StateStream<State, T>): Flow<T> =
        synchronized(streams) { streams.getOrPut(key) { stream.open(uiState, viewModelScope) } } as Flow<T>

    /**
     * Returns a time-travel debugger when this ViewModel has TimeTravelMiddleware in its middlewares.
     * Used by the time-travel overlay; does not expose the state holder or middleware.
     */
    fun getTimeTravelDebugger(): TimeTravelDebugger<State, Intent, NavigationEvent>? =
        middlewares
            .filterIsInstance<TimeTravelMiddleware<State, Intent>>()
            .firstOrNull()
            ?.let { TimeTravelDebugger(stateHolder, timeTravelMiddleware = it) }

    override fun onCleared() {
        persistHistoryBeforeClear()
        super.onCleared()
    }

    private fun persistHistoryBeforeClear() {
        val stateHistoryStorage = stateHistoryStorage ?: return
        val persistenceScope = persistenceScope ?: return
        val timeTravelDebugger = getTimeTravelDebugger() ?: return
        val historyFlow = timeTravelDebugger.getHistoryStateFlow()

        persistenceScope.launch {
            try {
                val history = historyFlow.first()
                if (history.isNotEmpty()) {
                    stateHistoryStorage.saveHistory(history)
                }
            } catch (e: Exception) {
                onPersistenceError?.invoke(e)
            }
        }
    }
}
