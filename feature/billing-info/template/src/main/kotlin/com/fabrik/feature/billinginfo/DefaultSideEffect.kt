package com.fabrik.feature.billinginfo

import com.fabrik.feature.address.Address
import com.fabrik.feature.address.AddressIntent
import com.fabrik.feature.address.AddressUiState
import com.fabrik.mvi.SideEffect

fun SaveBuyerInfo(repository: BillingInfoRepository) = SideEffect<BuyerInfoUiState, BuyerInfoIntent> { state ->
    val buyerInfo = BuyerInfo(name = state.firstName, lastName = state.lastName)

    repository.upsertBuyer(buyer = buyerInfo)

    BuyerInfoIntent.BuyerInfoSaved
}

fun SaveAddress(repository: BillingInfoRepository) = SideEffect<AddressUiState, AddressIntent> { state ->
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