package com.fabrik.feature.address.presentation

import com.fabrik.feature.address.Address
import com.fabrik.feature.address.AddressIntent
import com.fabrik.feature.address.AddressRepository
import com.fabrik.feature.address.AddressUiState
import com.fabrik.mvi.OneShotSideEffect
import com.fabrik.mvi.SideEffect

fun SaveAddress(repository: AddressRepository) = OneShotSideEffect <AddressUiState, AddressIntent> { state, _ ->
    val address = Address(
        street = state.street,
        city = state.city,
        zip = state.zip,
        country = state.country
    )

    repository.upsert(address)

    AddressIntent.AddressSaved
}
