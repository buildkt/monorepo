package com.buildkt.feature.account

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.navigation
import com.buildkt.feature.account.presentation.ProfileReducer
import com.buildkt.feature.account.presentation.profilePane
import com.buildkt.feature.address.addressFlowNavigation
import com.buildkt.feature.address.domain.AddressRepository
import com.buildkt.feature.userinfo.domain.UserInfoRepository
import com.buildkt.feature.userinfo.userInfoFlowNavigation
import com.buildkt.mvi.android.navigateToRoute

fun NavGraphBuilder.accountFlowNavigation(
    navController: NavController,
    route: String,
    addressRepository: AddressRepository,
    userInfoRepository: UserInfoRepository,
) {
    navigation(
        route = route,
        startDestination = AccountRoutes.Landing.route,
    ) {
        profilePane(navController, route = AccountRoutes.Landing.route) {
            reducer = ProfileReducer

            sideEffects {
                onAddressesTapped = navigateToRoute { _, _ -> AccountRoutes.Addresses.route }
                onProfileTapped = navigateToRoute { _, _ -> AccountRoutes.UserInfo.route }
            }
        }

        addressFlowNavigation(
            navController,
            route = AccountRoutes.Addresses.route,
            addressRepository = addressRepository,
        )

        userInfoFlowNavigation(
            navController,
            route = AccountRoutes.UserInfo.route,
            addressRepository = addressRepository,
            userInfoRepository = userInfoRepository,
        )
    }
}

sealed interface AccountRoutes {
    val route: String

    companion object : AccountRoutes {
        override val route = "account"
    }

    data object Landing : AccountRoutes {
        override val route = "account/landing"
    }

    data object Addresses : AccountRoutes {
        override val route = "account/addresses"
    }

    data object UserInfo : AccountRoutes {
        override val route = "account/user_info"
    }
}
