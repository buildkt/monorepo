package com.fabrik.form.card.ui.pane

import com.fabrik.mvi.Reducer
import com.fabrik.mvi.SideEffectHandler
import com.fabrik.mvi.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class CardFormViewModel @Inject constructor(
    reducer: Reducer<CardFormState, CardFormIntent, CardSideEffect>,
    sideEffectHandler: SideEffectHandler<CardFormState, CardFormIntent, CardSideEffect>,
) : ViewModel<CardFormState, CardFormIntent, CardSideEffect>(
    initialState = CardFormState(),
    reducer = reducer,
    sideEffectHandler = sideEffectHandler
)
