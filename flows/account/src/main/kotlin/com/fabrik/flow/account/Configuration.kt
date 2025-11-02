package com.fabrik.flow.account

import androidx.compose.runtime.Composable
import com.fabrik.design.component.DynamicTopAppBar

/**
 * Defines the complete, reusable configuration for the Profile screen.
 */
data class AccountConfiguration(val presentation: AccountPresentation = AccountPresentation()
)

/**
 * Defines the presentation-layer configuration for the Profile screen.
 *
 * @param route The navigation route for this screen.
 * @param topAppBar The composable lambda for rendering the top app bar.
 */
data class AccountPresentation(
    val route: String = AccountRoute,
    val topAppBar: @Composable () -> Unit = { DynamicTopAppBar(title = "Account") }
)

const val AccountFlowRoute = "acount_flow"
const val AccountRoute = "account"

const val EditProfileRoute = "profile/edit"

const val AddressesRoute = "profile/addresses"
const val NewAddressRoute = "profile/new_address"
