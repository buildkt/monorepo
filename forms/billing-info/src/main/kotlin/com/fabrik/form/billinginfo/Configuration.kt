package com.fabrik.form.billinginfo

import androidx.compose.runtime.Composable
import com.fabrik.design.component.DynamicTopAppBar
import com.fabrik.form.billinginfo.domain.usecase.SaveBillingInfoUseCase
import com.fabrik.form.billinginfo.domain.usecase.SaveBuyerInfoUseCase

/**
 * Defines the complete, reusable configuration for the BillingInfo screen.
 * It encapsulates presentation details and domain logic.
 *
 * @param presentation The configuration related to UI elements and navigation.
 * @param domain The configuration related to the business logic.
 */
data class BillingInfoConfiguration(
    val presentation: BillingInfoPresentation = BillingInfoPresentation(),
    val domain: BillingInfoDomain = BillingInfoDomain()
)

/**
 * Defines the presentation-layer configuration for the BillingInfo screen.
 *
 * @param route The navigation route for this screen.
 * @param topAppBar The composable lambda for rendering the top app bar.
 */
data class BillingInfoPresentation(
    val route: String = BillingInfoRoute,
    val topAppBar: @Composable () -> Unit = { DynamicTopAppBar(title = "Billing Information") }
)

/**
 * Defines the domain-layer configuration for the BillingInfo screen.
 *
 * @param saveBillingInfoUseCase Use case to execute when saving billing information.
 */
data class BillingInfoDomain(
    val saveBuyerInfoUseCase: SaveBuyerInfoUseCase = SaveBuyerInfoUseCase(),
    val saveBillingInfoUseCase: SaveBillingInfoUseCase = SaveBillingInfoUseCase()
)

/**
 * The default navigation route for the main billing info screen.
 * It can be overridden via [BillingInfoConfiguration].
 */
const val BillingInfoRoute = "billingInfo"

/**
 * The default navigation route for the the address form when it is access using the billing info screen.
 * It can be overridden via [BillingInfoConfiguration].
 */
const val BillingInfoAddressRoute = "billingInfo/address"


const val SavedBillingInfoId = "billing_info_id"
