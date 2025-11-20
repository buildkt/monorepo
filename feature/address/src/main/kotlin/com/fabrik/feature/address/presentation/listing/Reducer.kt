package com.fabrik.feature.address.presentation.listing

import androidx.compose.animation.core.copy
import com.fabrik.mvi.Reducer
import kotlinx.coroutines.flow.flowOf

class AddressListReducer(
    private val sideEffects: AddressListSideEffects
) : Reducer<AddressListUiState, AddressListIntent>() {

    override fun AddressListUiState.reduce(intent: AddressListIntent): AddressListUiState {
        return when (intent) {
            is AddressListIntent.PaneLaunched -> copy(isLoading = true)
            is AddressListIntent.AddressesLoaded -> copy(
                isLoading = false,
                addresses = flowOf(intent.addresses)
            )
            is AddressListIntent.AddressClicked -> copy( addresses = addresses
                //addresses = this
                    //.addresses
//                    flowOf(
//                    this.addresses.replayCache.first().map {
//                        it.copy(isSelected = it.id == intent.addressId)
//                    }
               // )
            )
            else -> this
        }
    }

    override fun sideEffect(
        state: AddressListUiState,
        intent: AddressListIntent
    ) = when (intent) {
        is AddressListIntent.PaneLaunched -> sideEffects.loadAddresses
        is AddressListIntent.BackClicked -> sideEffects.onBackClicked
        is AddressListIntent.AddNewAddressClicked -> sideEffects.onAddNewAddress
        is AddressListIntent.AddressClicked -> sideEffects.onAddressSelected
        is AddressListIntent.EditAddressClicked -> sideEffects.onEditAddress
        is AddressListIntent.AddressesLoaded -> null
    }
}
