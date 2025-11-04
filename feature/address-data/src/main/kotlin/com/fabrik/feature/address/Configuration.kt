package com.fabrik.feature.address

import android.app.Activity
import com.fabrik.design.component.DynamicTopAppBar
import dagger.hilt.android.EntryPointAccessors

fun defaultAddressConfiguration(activity: Activity) = addressConfiguration {
    val entryPoint = EntryPointAccessors.fromActivity(
        activity = activity,
        entryPoint = AddressEntryPoint::class.java
    )

    domain {
        saveAddressUseCase = entryPoint.getAddressSaveAddressUseCase()
    }

    presentation {
        route = AddressRoute
        topAppBar = { DynamicTopAppBar(title = "Address") }
    }
}
