
package com.fabrik.form.address

import com.fabrik.mvi.Reducer
import com.fabrik.mvi.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AddressViewModel @Inject constructor(
    reducer: Reducer<AddressUiState, AddressIntent>,
) : ViewModel<AddressUiState, AddressIntent>(
    initialState = AddressUiState(),
    reducer = reducer,
)
