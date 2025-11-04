package com.fabrik.form.account.defaults

import android.app.Activity
import com.fabrik.design.component.DynamicTopAppBar
import com.fabrik.flow.account.AccountConfiguration
import com.fabrik.flow.account.AccountEntryPoint
import com.fabrik.flow.account.AccountFlowRoute
import com.fabrik.flow.account.accountConfiguration
import dagger.hilt.android.EntryPointAccessors

fun defaultAccountConfiguration(activity: Activity): AccountConfiguration {
    val entryPoint = EntryPointAccessors.fromActivity(
        activity = activity,
        entryPoint = AccountEntryPoint::class.java
    )

    return accountConfiguration {
        domain {
            saveAddressUseCase = entryPoint.getAccountSaveAddressUseCase()

            saveBillingInfoAddressUseCase = entryPoint.getAccountSaveBillingInfoAddressUseCase()
            saveBillingInfoBuyerInfoUseCase = entryPoint.getAccountSaveBillingInfoBuyerInfoUseCase()
            saveBillingInfoUseCase = entryPoint.getAccountSaveBillingInfoUseCase()
        }

        presentation {
            route = AccountFlowRoute
            topAppBar = { DynamicTopAppBar(title = "Account") }
        }
    }
}
