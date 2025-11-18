package com.fabrik.mvi

import android.util.Log
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

abstract class ViewModel<S, I : Any>(
    initialState: S,
    private val reducer: Reducer<S, I>,
) : androidx.lifecycle.ViewModel() {

    private val _navigationEvents = MutableSharedFlow<NavigationEvent>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val navigationEvents: SharedFlow<NavigationEvent> = _navigationEvents

    private val _uiState = MutableStateFlow(value = initialState)
    val state: StateFlow<S> = _uiState

    fun onIntent(intent: I) {
        Log.i("ViewModel", "onIntent called. Intent is $intent")

        val (newUiState, sideEffect) = reducer.reduce(state = state.value, intent)
        _uiState.value = newUiState
        Log.i("ViewModel", "UI state updated. New state is: $newUiState")

        if (sideEffect != null) {
            Log.i("ViewModel", "Executing side effect! Side effect is $sideEffect")

            viewModelScope.launch {
                val sideEffectResult = sideEffect(state = state.value, intent)

                when (sideEffectResult) {
                    is SideEffectResult.NewIntent -> onIntent(intent = sideEffectResult.intent)
                    is SideEffectResult.NewIntents -> sideEffectResult.intents.collect(collector = ::onIntent)
                    is SideEffectResult.Navigation -> _navigationEvents.emit(value = sideEffectResult.event)
                    is SideEffectResult.NoOp -> { /* Do nothing */ }
                }
            }
        }
    }
}
