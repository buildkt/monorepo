package com.fabrik.form.billinginfo

import androidx.compose.runtime.Composable
import com.fabrik.config.GenerateConfigurationDsl
import com.fabrik.feature.address.domain.SaveAddressUseCase
import com.fabrik.form.billinginfo.domain.usecase.SaveBillingInfoUseCase
import com.fabrik.form.billinginfo.domain.usecase.SaveBuyerInfoUseCase

/**
 * Defines the complete, reusable configuration for the BillingInfo screen.
 * It encapsulates presentation details and domain logic.
 *
 * @param presentation The configuration related to UI elements and navigation.
 * @param domain The configuration related to the business logic.
 */
@GenerateConfigurationDsl
data class BillingInfoConfiguration(
    val presentation: BillingInfoPresentation,
    val domain: BillingInfoDomain,
)

/**
 * Defines the presentation-layer configuration for the BillingInfo screen.
 *
 * @param route The navigation route for this screen.
 * @param topAppBar The composable lambda for rendering the top app bar.
 */
data class BillingInfoPresentation(
    val route: String = BillingInfoRoute,
    val topAppBar: @Composable () -> Unit,
)

/**
 * Defines the domain-layer configuration for the BillingInfo screen.
 *
 * @param saveBillingInfoUseCase Use case to execute when saving billing information.
 */
data class BillingInfoDomain(
    val saveAddressUseCase: SaveAddressUseCase,
    val saveBuyerInfoUseCase: SaveBuyerInfoUseCase,
    val saveBillingInfoUseCase: SaveBillingInfoUseCase,
)

/**
 * The default navigation route for the main billing info screen.
 * It can be overridden via [BillingInfoConfiguration].
 */
const val BillingInfoRoute = "billingInfo"

/**
 * The default navigation route for the the BillingInfo form when it is access using the billing info screen.
 * It can be overridden via [BillingInfoConfiguration].
 */
const val BillingInfoAddressRoute = "billingInfo/address"

/**
 * The default navigation route for the the billing info form when it is access using the billing info screen.
 * It can be overridden via [BillingInfoConfiguration].
 */
const val SavedBillingInfoId = "billing_info_id"
