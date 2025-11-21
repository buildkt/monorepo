package com.fabrik.feature.address.presentation

import com.fabrik.feature.address.Address
import com.fabrik.feature.address.AddressRepository
import com.fabrik.feature.address.presentation.create.AddressIntent
import com.fabrik.feature.address.presentation.create.AddressUiState
import com.fabrik.mvi.intentSideEffect

fun SaveAddress(repository: AddressRepository) = intentSideEffect <AddressUiState, AddressIntent> { state, _ ->
    val address = Address(
        street = state.street,
        city = state.city,
        zip = state.zip,
        country = state.country
    )

    repository.upsert(address)

    AddressIntent.AddressSaved
}
