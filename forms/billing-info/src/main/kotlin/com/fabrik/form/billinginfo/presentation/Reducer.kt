package com.fabrik.form.billinginfo.presentation

import com.fabrik.form.address.SavedAddressId
import com.fabrik.form.billinginfo.BillingInfoAddressRoute
import com.fabrik.form.billinginfo.SavedBillingInfoId
import com.fabrik.form.billinginfo.domain.usecase.SaveBillingInfoUseCase
import com.fabrik.form.billinginfo.domain.usecase.SaveBuyerInfoUseCase
import com.fabrik.form.billinginfo.presentation.BillingInfoIntent.CompleteAddressForm
import com.fabrik.form.billinginfo.presentation.BillingInfoIntent.BuyerInfoCompleted
import com.fabrik.form.billinginfo.presentation.BillingInfoIntent.FirstNameChanged
import com.fabrik.form.billinginfo.presentation.BillingInfoIntent.FirstNameValidationError
import com.fabrik.form.billinginfo.presentation.BillingInfoIntent.LastNameChanged
import com.fabrik.form.billinginfo.presentation.BillingInfoIntent.LastNameValidationError
import com.fabrik.form.billinginfo.presentation.BillingInfoIntent.BillingInfoSaveError
import com.fabrik.form.billinginfo.presentation.BillingInfoIntent.BillingInfoSaved
import com.fabrik.form.billinginfo.presentation.BillingInfoIntent.SaveBillingInfo
import com.fabrik.mvi.GenerateViewModel
import com.fabrik.mvi.NavigationSideEffect
import com.fabrik.mvi.PopNavigationSideEffect
import com.fabrik.mvi.Reducer
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject

@GenerateViewModel
class BillingInfoReducer @AssistedInject constructor(
    @Assisted private val saveBuyerInfoUseCase: SaveBuyerInfoUseCase,
    @Assisted private val saveBillingInfoUseCase: SaveBillingInfoUseCase
): Reducer<BillingInfoUiState, BillingInfoIntent>() {

    @AssistedFactory interface Factory {
        fun create(
            saveBuyerInfoUseCase: SaveBuyerInfoUseCase,
            saveBillingInfoUseCase: SaveBillingInfoUseCase,
        ): BillingInfoReducer
    }

    override fun BillingInfoUiState.reduce(intent: BillingInfoIntent) = when (intent) {
        is FirstNameChanged -> copy(
            firstName = intent.value, firstNameError = null
        )
        is FirstNameValidationError -> copy(
            firstNameError = intent.error
        )
        is LastNameChanged -> copy(
            lastName = intent.value, lastNameError = null
        )
        is LastNameValidationError -> copy(
            lastNameError = intent.error
        )
        is BuyerInfoCompleted -> copy(
            isLoading = true,
        )
        is CompleteAddressForm -> copy(
            isLoading = false,
        )
        is SaveBillingInfo -> copy(
            isLoading = true,
        )
        is BillingInfoSaved -> copy(
            isLoading = false,
        )
        is BillingInfoSaveError -> copy(
            isLoading = false,
        )
    }

    override fun sideEffect(state: BillingInfoUiState, intent: BillingInfoIntent) = when (intent) {
        is FirstNameChanged -> validateName
        is LastNameChanged -> validateLasName
        is BuyerInfoCompleted -> saveBuyerInfo(saveBuyerInfoUseCase)
        is CompleteAddressForm -> NavigationSideEffect(route = BillingInfoAddressRoute)
        is SaveBillingInfo -> saveBillingInfo(saveBillingInfoUseCase)
        is BillingInfoSaved -> PopNavigationSideEffect(key = SavedBillingInfoId, result = "123") // TODO hardcoded id
        else -> null
    }
}
