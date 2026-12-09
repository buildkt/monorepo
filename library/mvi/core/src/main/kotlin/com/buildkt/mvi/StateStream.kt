package com.buildkt.mvi

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * A stream the screen shows next to its state rather than inside it, a paged list being the usual case.
 *
 * Reduced state should be plain, comparable data. A `Flow<PagingData<…>>` in a `UiState` or an `Intent` is neither:
 * two states never compare equal, time travel can't restore one, and re-mapping the flow on every reduction restarts
 * the pager. A `StateStream` opens its flow once per ViewModel instead, from the screen's state, so it can follow
 * whatever in the state it depends on (a search query, say) and cache in its scope (`cachedIn(scope)` for paging).
 *
 * Pass one to the Pane with `@MviStream` on a `Flow<T>` parameter; the generated navigation code opens it through the
 * ViewModel, which keeps it across recompositions and configuration changes.
 *
 * @param S The screen's UI state.
 * @param T The type of the stream's values, such as `PagingData<ProductUiState>`.
 */
fun interface StateStream<S, out T> {

    /**
     * Opens the stream. Called once per ViewModel.
     *
     * @param state The screen's state, for streams that depend on it.
     * @param scope Lives as long as the ViewModel: cache the stream in it, such as with `cachedIn(scope)`.
     */
    fun open(state: StateFlow<S>, scope: CoroutineScope): Flow<T>
}
