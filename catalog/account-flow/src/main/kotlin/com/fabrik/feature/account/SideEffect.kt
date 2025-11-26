package com.fabrik.feature.account

import com.fabrik.feature.address.Address
import com.fabrik.feature.address.presentation.create.CreateAddressIntent
import com.fabrik.feature.address.presentation.create.CreateAddressUiState
import com.fabrik.feature.billinginfo.domain.BuyerInfo
import com.fabrik.feature.billinginfo.presentation.BuyerInfoIntent
import com.fabrik.feature.billinginfo.presentation.BuyerInfoUiState
import com.fabrik.flow.account.domain.AccountRepository
import com.fabrik.mvi.sideEffect

fun SaveBuyerInfo(repository: AccountRepository) = sideEffect<BuyerInfoUiState, BuyerInfoIntent> { state, _ ->
    val buyerInfo = BuyerInfo(name = state.firstName, lastName = state.lastName)

    repository.upsertBuyer(buyer = buyerInfo)

    BuyerInfoIntent.BuyerInfoSaved
}

fun SaveAddress(repository: AccountRepository) = sideEffect<CreateAddressUiState, CreateAddressIntent> { state, _ ->
    val address = Address(
        street = state.street,
        city = state.city,
        zip = state.zip,
        country = state.country
    )

    repository.upsertAddress(address)

    CreateAddressIntent.AddressSaved
}
