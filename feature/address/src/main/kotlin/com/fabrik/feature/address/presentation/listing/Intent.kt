package com.fabrik.feature.address.presentation.listing

sealed interface AddressListIntent {
    data object PaneLaunched : AddressListIntent
    data object BackClicked : AddressListIntent
    data object AddNewAddressClicked : AddressListIntent
    data class AddressClicked(val addressId: String) : AddressListIntent
    data class EditAddressClicked(val addressId: String) : AddressListIntent
    data class AddressesLoaded(val addresses: List<AddressListUiState.AddressItem>) : AddressListIntent
}
