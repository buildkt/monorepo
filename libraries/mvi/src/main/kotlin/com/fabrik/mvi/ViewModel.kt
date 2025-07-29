package com.fabrik.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fabrik.udf.StateHolder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

abstract class ViewModel<State: Any, ParentIntent: Any>(
    initialState: State,
    private val reducer: Reducer<State, ParentIntent>,
    private val middlewares: Set<@JvmSuppressWildcards Middleware<State, ParentIntent, *>>
) : ViewModel(), StateHolder<State, ParentIntent> {

    private val _state = MutableStateFlow(value = initialState)
    override val state: StateFlow<State> = _state.asStateFlow()

    override fun onEvent(event: ParentIntent) {
        val intentScope = object: IntentScope<State, ParentIntent> {

            override val state get() = _state.value

            override fun dispatch(intent: ParentIntent) { onEvent(intent) }
        }

        viewModelScope.launch {
            middlewares
                .filter { it.intentClass == event::class.java }
                .onEach { middleware -> middleware.onEvent(intent = event, scope = intentScope) }
        }

        _state.value = reducer(_state.value, event)
    }
}
