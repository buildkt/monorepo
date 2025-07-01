
package com.fabrik.form.address

import com.fabrik.mvi.Reducer
import com.fabrik.mvi.ViewModel
import com.fabrik.mvi.Middleware
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AddressViewModel @Inject constructor(
    reducer: Reducer<AddressUiState, AddressIntent>,
    @AddressFormMiddleware middlewares: Set<@JvmSuppressWildcards Middleware<AddressUiState, AddressIntent, *>>
) : ViewModel<AddressUiState, AddressIntent>(
    initialUiState = AddressUiState(),
    reducer = reducer,
    middlewares = middlewares
)
