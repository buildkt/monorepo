package com.fabrik.feature.account

import com.fabrik.feature.address.Address
import com.fabrik.feature.address.AddressIntent
import com.fabrik.feature.address.AddressUiState
import com.fabrik.feature.billinginfo.BuyerInfo
import com.fabrik.feature.billinginfo.BuyerInfoIntent
import com.fabrik.feature.billinginfo.BuyerInfoUiState
import com.fabrik.mvi.OneShotSideEffect
import com.fabrik.mvi.SideEffect

fun SaveBuyerInfo(repository: AccountRepository) = OneShotSideEffect<BuyerInfoUiState, BuyerInfoIntent> { state, _ ->
    val buyerInfo = BuyerInfo(name = state.firstName, lastName = state.lastName)

    repository.upsertBuyer(buyer = buyerInfo)

    BuyerInfoIntent.BuyerInfoSaved
}

fun SaveAddress(repository: AccountRepository) = OneShotSideEffect<AddressUiState, AddressIntent> { state, _ ->
    val address = Address(
        street = state.street,
        city = state.city,
        zip = state.zip,
        country = state.country
    )

    repository.upsertAddress(address)

    AddressIntent.AddressSaved
}
