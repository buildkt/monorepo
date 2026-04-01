package com.buildkt.feature.userinfo

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.navigation
import com.buildkt.feature.address.domain.AddressRepository
import com.buildkt.feature.address.presentation.create.CreateAddressReducer
import com.buildkt.feature.address.presentation.create.createAddress
import com.buildkt.feature.address.presentation.create.createAddressPane
import com.buildkt.feature.address.presentation.create.createAddressValidateCity
import com.buildkt.feature.address.presentation.create.createAddressValidateCountry
import com.buildkt.feature.address.presentation.create.createAddressValidateStreet
import com.buildkt.feature.address.presentation.create.createAddressValidateZip
import com.buildkt.feature.userinfo.domain.UserInfoRepository
import com.buildkt.feature.userinfo.presentation.performSaveUserInfo
import com.buildkt.feature.userinfo.presentation.userInfoPane
import com.buildkt.feature.userinfo.presentation.userInfoReducer
import com.buildkt.feature.userinfo.presentation.validateLasName
import com.buildkt.feature.userinfo.presentation.validateName
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.navigateToEvent
import com.buildkt.mvi.android.navigateToRoute
import com.buildkt.mvi.android.showToast

fun NavGraphBuilder.userInfoFlowNavigation(
    navController: NavController,
    route: String,
    addressRepository: AddressRepository,
    userInfoRepository: UserInfoRepository,
) = navigation(
    route = route,
    startDestination = UserInfoRoutes.AddUserInfo.route,
) {
    userInfoPane(navController = navController, route = UserInfoRoutes.AddUserInfo.route) {
        reducer = userInfoReducer()

        sideEffects {
            backClicked = navigateToEvent(event = NavigationEvent.PopBack)
            firstNameChanged = validateName
            lastNameChanged = validateLasName

            saveUserInfo = performSaveUserInfo(userInfoRepository)
            userInfoSaved = navigateToRoute { _, _ -> UserInfoRoutes.AddAddress.route }
        }
    }

    createAddressPane(navController, route = UserInfoRoutes.AddAddress.route) {
        reducer = CreateAddressReducer

        sideEffects {
            backClicked = navigateToEvent(event = NavigationEvent.PopBack)

            streetChanged = createAddressValidateStreet
            cityChanged = createAddressValidateCity
            zipChanged = createAddressValidateZip
            countryChanged = createAddressValidateCountry

            saveAddress = createAddress(repository = addressRepository)
            saveAddressResultSuccess =
                navigateToEvent(
                    event = NavigationEvent.PopUpTo(route = UserInfoRoutes.AddUserInfo.route, inclusive = true),
                )
            saveAddressResultFailure = showToast(message = "Ops! Something went wrong")
        }
    }
}

sealed interface UserInfoRoutes {
    val route: String

    companion object : UserInfoRoutes {
        override val route = "user_info"
    }

    data object AddUserInfo : UserInfoRoutes {
        override val route = "user_info/add"
    }

    data object AddAddress : UserInfoRoutes {
        override val route = "user_info/add/address"
    }
}
