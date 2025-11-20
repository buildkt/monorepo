package com.fabrik.feature.account

import android.app.Activity
import com.fabrik.feature.address.addressConfiguration
import com.fabrik.flow.account.presentation.AccountConfiguration
import com.fabrik.flow.account.presentation.EditProfileRoute
import com.fabrik.flow.account.accountConfiguration
import com.fabrik.flow.account.profileConfiguration
import com.fabrik.feature.billinginfo.buyerInfoConfiguration
import com.fabrik.mvi.PopBackSideEffect
import dagger.hilt.android.EntryPointAccessors

fun defaultAccountConfiguration(activity: Activity): AccountConfiguration {
    val entryPoint = EntryPointAccessors.fromActivity(
        activity = activity,
        entryPoint = AccountEntryPoint::class.java
    )

    return accountConfiguration(route = AccountFlowRoute) {
        profileScreen = profileConfiguration(route = AccountRoute) {

        }

        editProfileScreen = buyerInfoConfiguration(route = EditProfileRoute) {
            sideEffects {
                saveBuyerInfo = SaveBuyerInfo(repository = entryPoint.getAccountRepository())
                buyerInfoSaved = PopBackSideEffect()
            }
        }

        addressScreen = addressConfiguration(route = NewAddressRoute) {
            sideEffects {
                saveAddress = SaveAddress(repository = entryPoint.getAccountRepository())
                addressSaved = PopBackSideEffect()
            }
        }
    }
}

const val AccountFlowRoute = "account_flow"
const val AccountRoute = "account"
const val NewAddressRoute = "profile/new_address"
