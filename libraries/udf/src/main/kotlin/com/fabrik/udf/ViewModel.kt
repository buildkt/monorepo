package com.fabrik.udf

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

abstract class ViewModel<State, Event>(
    initialState: State
) : ViewModel(), StateHolder<State, Event> {

    private val _state = MutableStateFlow(value = initialState)
    override val state: StateFlow<State> = _state.asStateFlow()

    abstract override fun onEvent(event: Event)

    protected fun setState(newState: State) {
        _state.value = newState
    }
}
