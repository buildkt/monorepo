package com.fabrik.form.billinginfo.defaults

import android.app.Activity
import com.fabrik.design.component.DynamicTopAppBar
import com.fabrik.form.billinginfo.BillingInfoConfiguration
import com.fabrik.form.billinginfo.BillingInfoEntryPoint
import com.fabrik.form.billinginfo.BillingInfoRoute
import com.fabrik.form.billinginfo.billingInfoConfiguration
import dagger.hilt.android.EntryPointAccessors

fun defaultBillingInfoConfiguration(activity: Activity): BillingInfoConfiguration {
    val entryPoint = EntryPointAccessors.fromActivity(
        activity = activity,
        entryPoint = BillingInfoEntryPoint::class.java
    )

    return billingInfoConfiguration {

        domain {
            saveAddressUseCase = entryPoint.getBillingInfoSaveAddressUseCase()
            saveBuyerInfoUseCase = entryPoint.getBillingInfoSaveBuyerInfoUseCase()
            saveBillingInfoUseCase = entryPoint.getBillingInfoSaveBillingInfoUseCase()
        }

        presentation {
            route = BillingInfoRoute
            topAppBar = { DynamicTopAppBar(title = "Billing Info") }
        }
    }
}