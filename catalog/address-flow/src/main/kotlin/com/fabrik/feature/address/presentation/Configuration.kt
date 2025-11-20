package com.fabrik.feature.address.presentation

import android.app.Activity
import com.fabrik.feature.address.AddressEntryPoint
import com.fabrik.feature.address.addressConfiguration
import com.fabrik.mvi.PopBackSideEffect
import dagger.hilt.android.EntryPointAccessors

fun defaultAddressConfiguration(activity: Activity) = addressConfiguration(route = AddressRoute) {
    val entryPoint = EntryPointAccessors.fromActivity(
        activity = activity,
        entryPoint = AddressEntryPoint::class.java
    )

    sideEffects {
        saveAddress = SaveAddress(repository = entryPoint.getAddressRepository())
        addressSaved = PopBackSideEffect()
    }
}

const val AddressRoute = "address"