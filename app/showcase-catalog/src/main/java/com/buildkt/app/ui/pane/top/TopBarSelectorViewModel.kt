package com.buildkt.app.ui.pane.top

import androidx.lifecycle.SavedStateHandle
import com.buildkt.mvi.Reducer
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class TopBarSelectorViewModel @Inject constructor(
    reducer: Reducer<TopBarSelectorUiState, TopBarSelectorIntent>,
    savedStateHandle: SavedStateHandle,
) : ViewModel<TopBarSelectorUiState, TopBarSelectorIntent>(
    initialState = TopBarSelectorUiState(
        appId = checkNotNull(savedStateHandle[TopBarSelectorAppNameParameter]),
        isDefaultTopBarSelected = true,
        isPrimaryTopBarSelected = false,
    ),
    reducer = reducer,
)