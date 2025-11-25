package com.fabrik.feature.address.presentation.listing

import com.fabrik.feature.address.domain.AddressRepository
import com.fabrik.mvi.SideEffect
import com.fabrik.mvi.SideEffects
import com.fabrik.mvi.android.NavigationEvent
import com.fabrik.mvi.android.navigationSideEffect
import com.fabrik.mvi.sideEffect
import com.fabrik.mvi.noOpSideEffect
import kotlinx.coroutines.flow.map

fun loadAddresses(repository: AddressRepository) = sideEffect<AddressListUiState, AddressListIntent> { _, _ ->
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
