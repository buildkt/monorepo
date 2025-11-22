package com.fabrik.feature.address.presentation.listing

import kotlinx.coroutines.flow.Flow

sealed interface AddressListIntent {

    data object PaneLaunched : AddressListIntent
    data object BackClicked : AddressListIntent

    data object AddNewAddressSelected : AddressListIntent
    data class AddressSelected(val addressId: Long) : AddressListIntent
    data class EditAddressSelected(val addressId: Long) : AddressListIntent

    sealed interface LoadAddressesResult : AddressListIntent {
        data class Success(val addresses: Flow<List<AddressListUiState.AddressItem>>) : LoadAddressesResult
        data class Failure(val message: String) : LoadAddressesResult
    }
}
