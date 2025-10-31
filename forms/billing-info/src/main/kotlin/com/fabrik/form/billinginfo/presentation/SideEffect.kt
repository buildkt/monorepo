package com.fabrik.form.billinginfo.presentation

import com.fabrik.form.billinginfo.domain.BillingInfo
import com.fabrik.form.billinginfo.domain.BuyerInfo
import com.fabrik.form.billinginfo.domain.usecase.SaveBillingInfoUseCase
import com.fabrik.form.billinginfo.domain.usecase.SaveBuyerInfoUseCase
import com.fabrik.form.billinginfo.presentation.BillingInfoIntent.CompleteAddressForm
import com.fabrik.form.billinginfo.presentation.BillingInfoIntent.FirstNameValidationError
import com.fabrik.form.billinginfo.presentation.BillingInfoIntent.LastNameValidationError
import com.fabrik.form.billinginfo.presentation.BillingInfoIntent.BillingInfoSaveError
import com.fabrik.mvi.SideEffect

val validateName = SideEffect<BillingInfoUiState, BillingInfoIntent> { state ->
    val firstName = state.firstName

    if (firstName.length <= 2) FirstNameValidationError(error = "Invalid name")
    else null
}

val validateLasName = SideEffect<BillingInfoUiState, BillingInfoIntent> { state ->
    val lastName = state.lastName

    if (lastName.length <= 2) LastNameValidationError(error = "Invalid last name")
    else null
}

fun saveBuyerInfo(saveBuyerInfoUseCase: SaveBuyerInfoUseCase) = SideEffect<BillingInfoUiState, BillingInfoIntent> { state ->
    saveBuyerInfoUseCase(name = state.firstName, lastName = state.lastName)

    CompleteAddressForm
}

fun saveBillingInfo(saveBillingInfoUseCase: SaveBillingInfoUseCase) = SideEffect<BillingInfoUiState, BillingInfoIntent> { state ->
    saveBillingInfoUseCase(
        billingInfo = BillingInfo(
            buyerInfo = BuyerInfo(name = state.firstName, lastName = state.lastName)
        )
    )

    if (state.firstName == "Error") BillingInfoSaveError(error = "Something went wrong")
    else BillingInfoIntent.BillingInfoSaved
}
