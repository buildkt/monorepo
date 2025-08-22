
package com.fabrik.form.address

import com.fabrik.mvi.Reducer
import com.fabrik.mvi.SideEffectHandler
import com.fabrik.mvi.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AddressViewModel @Inject constructor(
    reducer: Reducer<AddressUiState, AddressIntent, AddressSideEffect>,
    sideEffectHandler: SideEffectHandler<AddressUiState, AddressIntent, AddressSideEffect>,
) : ViewModel<AddressUiState, AddressIntent, AddressSideEffect>(
    initialState = AddressUiState(),
    reducer = reducer,
    sideEffectHandler = sideEffectHandler
)
