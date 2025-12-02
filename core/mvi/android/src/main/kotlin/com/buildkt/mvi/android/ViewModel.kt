package com.buildkt.mvi.android

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildkt.mvi.Middleware
import com.buildkt.mvi.Reducer
import com.buildkt.mvi.SideEffectHandler
import com.buildkt.mvi.SideEffectResult
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * An Android-specific [ViewModel] that acts as the engine for the MVI architecture.
 *
 * It hosts the state, processes intents, and manages the lifecycle of side effects, connecting
 * the pure MVI core (`Reducer`, `SideEffect`) to the Android ecosystem (`viewModelScope`).
 *
 * This class is designed to be automatically generated and instantiated by an annotation processor,
 * not manually subclassed by feature developers.
 *
 * @param S The type of the screen's state.
 * @param I The type of the screen's intents.
 * @param initialState The initial state of the screen.
 * @param reducer The [Reducer] responsible for state evolution and side effect determination.
 */
abstract class ViewModel<S, I : Any>(
    initialState: S,
    private val reducer: Reducer<S, I>,
    private val sideEffects: SideEffectHandler<S, I>,
    private val middlewares: List<Middleware<S, I>> = listOf(LogMiddleware()),
) : ViewModel() {
    /**
     * A hot flow for emitting one-shot navigation events.
     *
     * Using a [MutableSharedFlow] ensures that navigation events are delivered once and are not
     * re-emitted on configuration changes (e.g., screen rotation), preventing duplicate
     * navigation actions. It is designed to be collected by a UI-level coordinator.
     */
    private val _navigationEvents =
        MutableSharedFlow<NavigationEvent>(
            extraBufferCapacity = 1,
            onBufferOverflow = BufferOverflow.DROP_OLDEST,
        )
    val navigationEvents: SharedFlow<NavigationEvent> = _navigationEvents

    /**
     * A hot flow for emitting one-shot UI events like Snackbars or Toasts.
     * This follows the same pattern as navigationEvents to ensure events are consumed once.
     */
    private val _uiEvents =
        MutableSharedFlow<UiEvent>(
            extraBufferCapacity = 1,
            onBufferOverflow = BufferOverflow.DROP_OLDEST,
        )
    val uiEvents: SharedFlow<UiEvent> = _uiEvents

    /**
     * The single source of truth for the screen's UI state.
     *
     * Using a [MutableStateFlow], it allows the UI to observe state changes reactively
     * and always have access to the latest state.
     */
    private val _uiState = MutableStateFlow(value = initialState)
    val uiState: StateFlow<S> = _uiState

    /**
     * The sole entry point for dispatching an [I]ntent to the ViewModel.
     *
     * This function orchestrates the MVI loop:
     * 1. Captures the current state.
     * 2. Uses the [reducer] to calculate the new state and determine the required [com.buildkt.mvi.SideEffect].
     * 3. Updates the [_uiState] to reflect the new state immediately.
     * 4. Launches a coroutine in [viewModelScope] to execute the side effect, if any.
     * 5. The result of the side effect may trigger new intents, continuing the loop.
     *
     * @param intent The intent to be processed.
     */
    fun onIntent(intent: I) {
        viewModelScope.launch {
            middlewares.forEach { it.onIntent(intent) }

            // Capture the state at the time of reduction to ensure consistency for the side effect.
            val stateAtTimeOfReduction = uiState.value
            with(receiver = reducer) {
                val newUiState = stateAtTimeOfReduction.reduce(intent)
                _uiState.value = newUiState
                middlewares.forEach { it.onStateReduced(newState = newUiState, intent) }
            }

            val sideEffect = sideEffects[intent]
            if (sideEffect != null) {
                middlewares.forEach { it.onSideEffect(sideEffect, intent) }

                // Execute the side effect with the same state snapshot used for its creation.
                val sideEffectResult = sideEffect(state = stateAtTimeOfReduction, intent)

                when (sideEffectResult) {
                    is SideEffectResult.NewIntent -> onIntent(intent = sideEffectResult.intent)
                    is SideEffectResult.NewIntents -> sideEffectResult.intents.collect(collector = ::onIntent)
                    is SideEffectResult.Navigation -> _navigationEvents.emit(value = sideEffectResult.event as NavigationEvent)
                    is SideEffectResult.NoOp -> { /* Do nothing */ }
                    is SideEffectResult.ShowUiEvent -> _uiEvents.emit(value = sideEffectResult.event as UiEvent)
                }
            }
        }
    }
}
