package com.fabrik.mvi

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.fabrik.udf.StateHolder
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

abstract class ViewModel<S, I : Any>(
    initialState: S,
    private val reducer: Reducer<S, I>,
) : androidx.lifecycle.ViewModel(), StateHolder<S, I> {

    private val _navigationEvents = MutableSharedFlow<NavigationEvent>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val navigationEvents: SharedFlow<NavigationEvent> = _navigationEvents

    private val _uiState = MutableStateFlow(value = initialState)
    override val state: StateFlow<S> = _uiState

    override fun onEvent(intent: I) {
        Log.i("ViewModel", "onIntent called. Intent is $intent")

        val (newUiState, sideEffect) = reducer.reduce(state.value, intent)
        _uiState.value = newUiState
        Log.i("ViewModel", "UI state updated. New state is: $newUiState")

        if (sideEffect != null) {
            Log.i("ViewModel", "Executing side effect! Side effect is $sideEffect")

            when {
                sideEffect.isNavigation() -> viewModelScope.launch {
                    _navigationEvents.emit(value = sideEffect.navigationEvent)
                }
                sideEffect.isObservable -> sideEffect
                    .observe(state = _uiState.value)
                    .onEach { newIntent ->
                        Log.i("ViewModel", "Side effect executed. Collected intent is: $newIntent")
                        onEvent(newIntent)
                    }
                    .launchIn(viewModelScope)
                else -> viewModelScope.launch {
                    val newIntent = sideEffect(state = _uiState.value) ?: return@launch

                    Log.i("ViewModel", "Side effect executed. New intent is: $newIntent")
                    onEvent(newIntent)
                }
            }
        }
    }
}
