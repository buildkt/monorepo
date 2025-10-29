package com.fabrik.form.billinginfo

import androidx.compose.runtime.Composable
import com.fabrik.design.component.DynamicTopAppBar

/**
 * Defines the complete, reusable configuration for the BillingInfo screen.
 * It encapsulates presentation details and domain logic.
 *
 * @param presentation The configuration related to UI elements and navigation.
 */
data class BillingInfoConfiguration(
    val presentation: BillingInfoPresentation = BillingInfoPresentation()
    // val domain: BillingInfoDomain = BillingInfoDomain() // Add this later if you need to inject use cases.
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
 * The default navigation route for the main billing info screen.
 * It can be overridden via [BillingInfoConfiguration].
 */
const val BillingInfoRoute = "billingInfo"
const val BillingInfoAddressRoute = "billingInfo/address"