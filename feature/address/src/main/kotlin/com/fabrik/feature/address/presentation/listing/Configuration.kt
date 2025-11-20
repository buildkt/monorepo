package com.fabrik.feature.address.presentation.listing

import com.fabrik.config.GenerateConfigurationDsl
import com.fabrik.mvi.noOpSideEffect
import com.fabrik.mvi.SideEffect
import com.fabrik.mvi.android.NavigationEvent
import com.fabrik.mvi.android.navigationSideEffect

@GenerateConfigurationDsl
data class AddressListConfiguration(
    val route: String,
    val sideEffects: AddressListSideEffects,
)

data class AddressListSideEffects(
    val loadAddresses: SideEffect<AddressListUiState, AddressListIntent> = loadAddresses(),
    val onBackClicked: SideEffect<AddressListUiState, AddressListIntent> = navigationSideEffect(event = NavigationEvent.PopBack),
    val onAddNewAddress: SideEffect<AddressListUiState, AddressListIntent> = noOpSideEffect(),
    val onAddressSelected: SideEffect<AddressListUiState, AddressListIntent> = noOpSideEffect(),
    val onEditAddress: SideEffect<AddressListUiState, AddressListIntent> = noOpSideEffect(),
)
