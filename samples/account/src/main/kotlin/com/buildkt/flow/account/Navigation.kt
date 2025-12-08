package com.buildkt.flow.account

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.navigation
import com.buildkt.feature.address.addressFlowNavigation
import com.buildkt.feature.address.domain.AddressRepository
import com.buildkt.feature.userinfo.domain.UserInfoRepository
import com.buildkt.feature.userinfo.userInfoFlowNavigation
import com.buildkt.flow.account.presentation.profilePane
import com.buildkt.flow.account.presentation.profileReducer
import com.buildkt.mvi.android.LogMiddleware
import com.buildkt.mvi.android.routeTo

fun NavGraphBuilder.accountFlowNavigation(
    navController: NavController,
    route: String,
    addressRepository: AddressRepository,
    userInfoRepository: UserInfoRepository
) {
    navigation(
        route = route,
        startDestination = ACCOUNT_LANDING_ROUTE
    ) {
        profilePane(navController, route = ACCOUNT_LANDING_ROUTE) {
            middlewares += LogMiddleware()

            reducer = profileReducer
            
            sideEffects {
                onAddressesTapped = routeTo { _, _ -> ACCOUNT_EDIT_USER_INFO_ROUTE }
                onProfileTapped = routeTo { _, _ -> ACCOUNT_ADDRESSES_ROUTE }
            }
        }

        addressFlowNavigation(
            navController,
            route = ACCOUNT_ADDRESSES_ROUTE,
            addressRepository = addressRepository
        )

        userInfoFlowNavigation(
            navController,
            route = ACCOUNT_EDIT_USER_INFO_ROUTE,
            addressRepository = addressRepository,
            userInfoRepository = userInfoRepository
        )
    }
}

const val ACCOUNT_FLOW_ROUTE = "account"

private const val ACCOUNT_LANDING_ROUTE = "account/landing"
private const val ACCOUNT_ADDRESSES_ROUTE = "account/addresses"
private const val ACCOUNT_EDIT_USER_INFO_ROUTE = "account/user_info"
