package com.fabrik.feature.address.presentation.listing

import com.fabrik.config.GenerateConfigurationDsl
import com.fabrik.mvi.NoOpSideEffect
import com.fabrik.mvi.PopBackSideEffect
import com.fabrik.mvi.SideEffect

@GenerateConfigurationDsl
data class AddressListConfiguration(
    val route: String,
    val sideEffects: AddressListSideEffects,
)

data class AddressListSideEffects(
    val loadAddresses: SideEffect<AddressListUiState, AddressListIntent> = loadAddresses(),
    val onBackClicked: SideEffect<AddressListUiState, AddressListIntent> = PopBackSideEffect(),
    val onAddNewAddress: SideEffect<AddressListUiState, AddressListIntent> = NoOpSideEffect(),
    val onAddressSelected: SideEffect<AddressListUiState, AddressListIntent> = NoOpSideEffect(),
    val onEditAddress: SideEffect<AddressListUiState, AddressListIntent> = NoOpSideEffect(),
)
