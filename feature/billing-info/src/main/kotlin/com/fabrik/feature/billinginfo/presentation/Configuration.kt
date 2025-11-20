package com.fabrik.feature.billinginfo.presentation

import com.fabrik.config.GenerateConfigurationDsl
import com.fabrik.feature.address.presentation.AddressConfiguration
import com.fabrik.mvi.NoOpSideEffect
import com.fabrik.mvi.SideEffect

@GenerateConfigurationDsl
data class BillingInfoConfiguration(
    val route: String,
    val buyerInfoScreen: BuyerInfoConfiguration,
    val addressScreen: AddressConfiguration,
)

@GenerateConfigurationDsl
data class BuyerInfoConfiguration(
    val route: String,
    val sideEffects: BuyerInfoSideEffects,
)

data class BuyerInfoSideEffects(
    val validateName: SideEffect<BuyerInfoUiState, BuyerInfoIntent> = ValidateName,
    val validateLasName: SideEffect<BuyerInfoUiState, BuyerInfoIntent> = ValidateLasName,
    val saveBuyerInfo: SideEffect<BuyerInfoUiState, BuyerInfoIntent> = NoOpSideEffect(),
    val buyerInfoSaved: SideEffect<BuyerInfoUiState, BuyerInfoIntent> = NoOpSideEffect(),
)
