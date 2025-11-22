package com.fabrik.feature.address.presentation.listing

import com.fabrik.mvi.Reducer

class AddressListReducer(
    private val sideEffects: AddressListSideEffects
) : Reducer<AddressListUiState, AddressListIntent>() {

    override fun AddressListUiState.reduce(intent: AddressListIntent) = when (intent) {
        is AddressListIntent.PaneLaunched -> copy(isLoading = true)
        is AddressListIntent.LoadAddressesResult.Success -> copy(isLoading = false, addresses = intent.addresses)
        is AddressListIntent.LoadAddressesResult.Failure -> copy(isLoading = false, error = intent.message)
        else -> this
    }

    override fun sideEffect(state: AddressListUiState, intent: AddressListIntent) = when (intent) {
        is AddressListIntent.PaneLaunched -> sideEffects.loadAddresses
        is AddressListIntent.BackClicked -> sideEffects.onBackClicked
        is AddressListIntent.AddNewAddressSelected -> sideEffects.onAddNewAddress
        is AddressListIntent.AddressSelected -> sideEffects.onAddressSelected
        is AddressListIntent.EditAddressSelected -> sideEffects.onEditAddress
        is AddressListIntent.LoadAddressesResult.Success -> null
        is AddressListIntent.LoadAddressesResult.Failure -> null
    }
}
