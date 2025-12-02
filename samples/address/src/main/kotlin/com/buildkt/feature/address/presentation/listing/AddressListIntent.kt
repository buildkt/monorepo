package com.buildkt.feature.address.presentation.listing

import com.buildkt.mvi.WithSideEffect
import kotlinx.coroutines.flow.Flow

sealed interface AddressListIntent {
    // Pane actions
    @WithSideEffect
    data object BackClicked : AddressListIntent

    @WithSideEffect
    data object PaneLaunched : AddressListIntent

    @WithSideEffect
    data class AddressSelected(
        val addressId: Long,
    ) : AddressListIntent

    @WithSideEffect
    data object AddNewAddress : AddressListIntent

    @WithSideEffect
    data class EditAddress(
        val addressId: Long,
    ) : AddressListIntent

    sealed interface LoadAddressesResult : AddressListIntent {
        data class Success(
            val addresses: Flow<List<AddressListUiState.AddressItem>>,
        ) : LoadAddressesResult

        data class Failure(
            val message: String,
        ) : LoadAddressesResult
    }
}
