package com.fabrik.form.address.defaults

import android.app.Activity
import com.fabrik.design.component.DynamicTopAppBar
import com.fabrik.form.address.AddressEntryPoint
import com.fabrik.form.address.AddressRoute
import com.fabrik.form.address.addressConfiguration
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
