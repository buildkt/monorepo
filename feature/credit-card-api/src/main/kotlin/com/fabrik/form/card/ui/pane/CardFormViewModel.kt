package com.fabrik.form.card.ui.pane

import com.fabrik.mvi.Reducer
import com.fabrik.mvi.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class CardFormViewModel @Inject constructor(
    reducer: Reducer<CardFormState, CardFormIntent>,
) : ViewModel<CardFormState, CardFormIntent>(
    initialState = CardFormState(),
    reducer = reducer,
)
