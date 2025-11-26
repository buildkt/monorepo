package com.fabrik.feature.address.presentation

import com.fabrik.feature.address.Address
import com.fabrik.feature.address.AddressRepository
import com.fabrik.feature.address.presentation.create.CreateAddressIntent
import com.fabrik.feature.address.presentation.create.CreateAddressUiState
import com.fabrik.mvi.sideEffect

fun SaveAddress(repository: AddressRepository) = sideEffect <CreateAddressUiState, CreateAddressIntent> { state, _ ->
    val address = Address(
        street = state.street,
        city = state.city,
        zip = state.zip,
        country = state.country
    )

    repository.upsert(address)

    CreateAddressIntent.AddressSaved
}
