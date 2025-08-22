package com.fabrik.app.ui.pane.top

import androidx.lifecycle.SavedStateHandle
import com.fabrik.mvi.Reducer
import com.fabrik.mvi.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class TopBarSelectorViewModel @Inject constructor(
    reducer: Reducer<TopBarSelectorUiState, TopBarSelectorIntent>,
    savedStateHandle: SavedStateHandle,
) : ViewModel<TopBarSelectorUiState, TopBarSelectorIntent>(
    initialState = TopBarSelectorUiState(
        appId = checkNotNull(savedStateHandle[TopBarSelectorAppNameParameter])
    ),
    reducer = reducer,
) {

    init {
        onEvent(TopBarSelectorIntent.ObserveColorScheme(id = state.value.appId))
    }
}
