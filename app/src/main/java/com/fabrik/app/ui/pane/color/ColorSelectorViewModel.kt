package com.fabrik.app.ui.pane.color

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.SavedStateHandle
import com.fabrik.mvi.Reducer
import com.fabrik.mvi.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ColorSelectorViewModel @Inject constructor(
    reducer: Reducer<ColorSelectorUIState, ColorSelectorIntent>,
    savedStateHandle: SavedStateHandle
) : ViewModel<ColorSelectorUIState, ColorSelectorIntent>(
    initialState = ColorSelectorUIState(
        appId = checkNotNull<String>(savedStateHandle[ColorSelectorAppIdParameter]),
        colorId = checkNotNull<String>(savedStateHandle[ColorSelectorColorIdParameter]),
        color = checkNotNull<String>(savedStateHandle[ColorSelectorColorParameter])
            .toULong()
            .let { Color(value = it) }
    ),
    reducer = reducer,
)
