package com.fabrik.feature.address.presentation.listing

import com.fabrik.mvi.WithSideEffect
import kotlinx.coroutines.flow.Flow

sealed interface AddressListIntent {
    @WithSideEffect
    data object PaneLaunched : AddressListIntent
    @WithSideEffect
    data object BackClicked : AddressListIntent

    @WithSideEffect
    data object AddNewAddressSelected : AddressListIntent
    @WithSideEffect
    data class AddressSelected(val addressId: Long) : AddressListIntent
    @WithSideEffect
    data class EditAddressSelected(val addressId: Long) : AddressListIntent

    sealed interface LoadAddressesResult : AddressListIntent {
        @WithSideEffect
        data class Success(val addresses: Flow<List<AddressListUiState.AddressItem>>) : LoadAddressesResult
        @WithSideEffect
        data class Failure(val message: String) : LoadAddressesResult
    }
}
