package com.fabrik.feature.billinginfo

import android.app.Activity
import com.fabrik.feature.address.addressConfiguration
import com.fabrik.mvi.NavigationSideEffect
import com.fabrik.mvi.PopBackSideEffect
import dagger.hilt.android.EntryPointAccessors

fun defaultBillingInfoConfiguration(activity: Activity) = billingInfoConfiguration(route = BillingInfoRoute) {
    val entryPoint = EntryPointAccessors.fromActivity(
        activity = activity,
        entryPoint = BillingInfoEntryPoint::class.java
    )

    buyerInfoScreen = buyerInfoConfiguration(route = BillingInfoBuyerRoute) {
        sideEffects {
            saveBuyerInfo = SaveBuyerInfo(repository = entryPoint.getBillingInfoRepository())
            buyerInfoSaved = NavigationSideEffect { _, _ -> BillingInfoAddressRoute }
        }
    }

    addressScreen = addressConfiguration(route = BillingInfoAddressRoute) {
        sideEffects {
            saveAddress = SaveAddress(repository = entryPoint.getBillingInfoRepository())
            addressSaved = PopBackSideEffect()
        }
    }
}

const val BillingInfoRoute = "billingInfo"
const val BillingInfoBuyerRoute = "billingInfo/buyer"
const val BillingInfoAddressRoute = "billingInfo/address"
