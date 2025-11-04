package com.fabrik.flow.account

import androidx.compose.runtime.Composable
import com.fabrik.config.GenerateConfigurationDsl
import com.fabrik.design.component.DynamicTopAppBar
import com.fabrik.feature.address.domain.SaveAddressUseCase
import com.fabrik.form.billinginfo.domain.usecase.SaveBillingInfoUseCase
import com.fabrik.form.billinginfo.domain.usecase.SaveBuyerInfoUseCase

@GenerateConfigurationDsl
data class AccountConfiguration(
    val domain: AccountDomain,
    val presentation: AccountPresentation
)

data class AccountDomain(
    val saveAddressUseCase: SaveAddressUseCase,

    val saveBillingInfoAddressUseCase: SaveAddressUseCase,
    val saveBillingInfoBuyerInfoUseCase: SaveBuyerInfoUseCase,
    val saveBillingInfoUseCase: SaveBillingInfoUseCase,
)

data class AccountPresentation(
    val route: String = AccountRoute,
    val topAppBar: @Composable () -> Unit = { DynamicTopAppBar(title = "Account") }
)

const val AccountFlowRoute = "account_flow"
const val AccountRoute = "account"

const val EditProfileRoute = "profile/edit"

const val AddressesRoute = "profile/addresses"
const val NewAddressRoute = "profile/new_address"
