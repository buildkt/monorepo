package com.fabrik.feature.billinginfo

import com.fabrik.feature.address.Address
import com.fabrik.feature.address.presentation.create.CreateAddressIntent
import com.fabrik.feature.address.presentation.create.CreateAddressUiState
import com.fabrik.feature.billinginfo.domain.BillingInfoRepository
import com.fabrik.feature.billinginfo.domain.BuyerInfo
import com.fabrik.mvi.sideEffect

fun SaveBuyerInfo(repository: BillingInfoRepository) = sideEffect<BuyerInfoUiState, BuyerInfoIntent> { state, _ ->
    val buyerInfo = BuyerInfo(name = state.firstName, lastName = state.lastName)

    repository.upsertBuyer(buyer = buyerInfo)

    BuyerInfoIntent.BuyerInfoSaved
}

fun SaveAddress(repository: BillingInfoRepository) = sideEffect<CreateAddressUiState, CreateAddressIntent> { state, _ ->
    val address = Address(
        street = state.street,
        city = state.city,
        zip = state.zip,
        country = state.country
    )

    repository.upsertAddress(address)

    CreateAddressIntent.AddressSaved
}
// TODO
//fun SaveBillingInfo(repository: BillingInfoRepository) = SideEffect<BuyerInfoUiState, BuyerInfoIntent> { state ->
//    // TODO
//
//    if (state.firstName == "Error") BuyerInfoIntent.BillingInfoSaveError(error = "Something went wrong")
//    else BuyerInfoIntent.BillingInfoSaved
//}