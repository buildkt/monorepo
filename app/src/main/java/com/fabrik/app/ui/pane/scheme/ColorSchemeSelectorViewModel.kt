package com.fabrik.app.ui.pane.scheme

import androidx.lifecycle.SavedStateHandle
import com.fabrik.mvi.Reducer
import com.fabrik.mvi.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ColorSchemeSelectorViewModel @Inject constructor(
    reducer: Reducer<ColorSchemeSelectorUIState, ColorSchemeSelectorIntent>,
    savedStateHandle: SavedStateHandle,
) : ViewModel<ColorSchemeSelectorUIState, ColorSchemeSelectorIntent>(
    initialState = ColorSchemeSelectorUIState(
        appId = checkNotNull(savedStateHandle[ColorSchemeSelectorAppNameParameter])
    ),
    reducer = reducer,
) {

    init {
        onIntent(ColorSchemeSelectorIntent.ObserveColorScheme(id = state.value.appId))
    }
}
