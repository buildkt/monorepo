package com.fabrik.feature.account

import com.fabrik.feature.address.Address
import com.fabrik.feature.address.presentation.AddressIntent
import com.fabrik.feature.address.presentation.AddressUiState
import com.fabrik.feature.billinginfo.domain.BuyerInfo
import com.fabrik.feature.billinginfo.presentation.BuyerInfoIntent
import com.fabrik.feature.billinginfo.presentation.BuyerInfoUiState
import com.fabrik.flow.account.domain.AccountRepository
import com.fabrik.mvi.OneShotSideEffect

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
