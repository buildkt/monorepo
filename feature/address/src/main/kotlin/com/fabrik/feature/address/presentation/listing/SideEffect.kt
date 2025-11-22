package com.fabrik.feature.address.presentation.listing

import com.fabrik.feature.address.domain.AddressRepository
import com.fabrik.mvi.intentSideEffect
import kotlinx.coroutines.flow.map

fun loadAddresses(repository: AddressRepository) = intentSideEffect<AddressListUiState, AddressListIntent> { _, _ ->
    try {
        val addresses = repository.obtainAddresses()

        AddressListIntent.LoadAddressesResult.Success(
            addresses = addresses.map { addresses ->
                addresses.map { address -> AddressListUiState.AddressItem(address, isSelected = false) }
            }
        )
    } catch (e: Exception) {
        AddressListIntent.LoadAddressesResult.Failure(message = e.message.orEmpty())
    }
}
