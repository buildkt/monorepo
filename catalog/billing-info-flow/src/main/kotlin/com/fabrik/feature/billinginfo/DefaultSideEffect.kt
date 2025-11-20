package com.fabrik.feature.billinginfo

import com.fabrik.feature.address.Address
import com.fabrik.feature.address.presentation.AddressIntent
import com.fabrik.feature.address.presentation.AddressUiState
import com.fabrik.feature.billinginfo.domain.BillingInfoRepository
import com.fabrik.feature.billinginfo.domain.BuyerInfo
import com.fabrik.mvi.OneShotSideEffect

fun SaveBuyerInfo(repository: BillingInfoRepository) = OneShotSideEffect<BuyerInfoUiState, BuyerInfoIntent> { state, _ ->
    val buyerInfo = BuyerInfo(name = state.firstName, lastName = state.lastName)

    repository.upsertBuyer(buyer = buyerInfo)

    BuyerInfoIntent.BuyerInfoSaved
}

fun SaveAddress(repository: BillingInfoRepository) = OneShotSideEffect<AddressUiState, AddressIntent> { state, _ ->
    val address = Address(
        street = state.street,
        city = state.city,
        zip = state.zip,
        country = state.country
    )

    repository.upsertAddress(address)

    AddressIntent.AddressSaved
}
// TODO
//fun SaveBillingInfo(repository: BillingInfoRepository) = SideEffect<BuyerInfoUiState, BuyerInfoIntent> { state ->
//    // TODO
//
//    if (state.firstName == "Error") BuyerInfoIntent.BillingInfoSaveError(error = "Something went wrong")
//    else BuyerInfoIntent.BillingInfoSaved
//}