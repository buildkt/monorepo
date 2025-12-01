package com.fabrik.feature.address.presentation.listing

import com.fabrik.mvi.Reducer

class AddressListReducer : Reducer<AddressListUiState, AddressListIntent>() {
    override fun AddressListUiState.reduce(intent: AddressListIntent) =
        when (intent) {
            is AddressListIntent.PaneLaunched -> copy(isLoading = true)
            is AddressListIntent.LoadAddressesResult.Success -> copy(isLoading = false, addresses = intent.addresses)
            is AddressListIntent.LoadAddressesResult.Failure -> copy(isLoading = false, error = intent.message)
            else -> this
        }
}
