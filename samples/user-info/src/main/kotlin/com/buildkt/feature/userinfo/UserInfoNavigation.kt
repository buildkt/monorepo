package com.buildkt.feature.userinfo

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.navigation
import com.buildkt.feature.address.domain.AddressRepository
import com.buildkt.feature.address.presentation.create.createAddress
import com.buildkt.feature.address.presentation.create.createAddressPane
import com.buildkt.feature.address.presentation.create.createAddressReducer
import com.buildkt.feature.address.presentation.create.createAddressValidateCity
import com.buildkt.feature.address.presentation.create.createAddressValidateCountry
import com.buildkt.feature.address.presentation.create.createAddressValidateStreet
import com.buildkt.feature.address.presentation.create.createAddressValidateZip
import com.buildkt.feature.userinfo.domain.UserInfoRepository
import com.buildkt.feature.userinfo.presentation.saveUserInfo
import com.buildkt.feature.userinfo.presentation.userInfoPane
import com.buildkt.feature.userinfo.presentation.userInfoReducer
import com.buildkt.feature.userinfo.presentation.validateLasName
import com.buildkt.feature.userinfo.presentation.validateName
import com.buildkt.mvi.android.LogMiddleware
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.navigate
import com.buildkt.mvi.android.routeTo
import com.buildkt.mvi.android.showToast

fun NavGraphBuilder.userInfoFlowNavigation(
    navController: NavController,
    route: String,
    addressRepository: AddressRepository,
    userInfoRepository: UserInfoRepository,
) = navigation(
    route = route,
    startDestination = ADD_USER_INFO_ROUTE,
) {
    userInfoPane(navController = navController, route = ADD_USER_INFO_ROUTE) {
        middlewares += LogMiddleware()

        reducer = userInfoReducer()

        sideEffects {
            backClicked = navigate(event = NavigationEvent.PopBack)
            firstNameChanged = validateName
            lastNameChanged = validateLasName

            saveUserInfo = saveUserInfo(userInfoRepository)
            userInfoSaved = routeTo { _, _ -> ADD_ADDRESS_ROUTE }
        }
    }

    createAddressPane(navController, route = ADD_ADDRESS_ROUTE) {
        middlewares += LogMiddleware()

        reducer = createAddressReducer()

        sideEffects {
            backClicked = navigate(event = NavigationEvent.PopBack)

            streetChanged = createAddressValidateStreet
            cityChanged = createAddressValidateCity
            zipChanged = createAddressValidateZip
            countryChanged = createAddressValidateCountry

            saveAddress = createAddress(repository = addressRepository)
            saveAddressResultSuccess = navigate(event = NavigationEvent.PopUpTo(route = ADD_USER_INFO_ROUTE, inclusive = true))
            saveAddressResultFailure = showToast(message = "Ops! Something went wrong")
        }
    }
}

const val USER_INFO_FLOW_ROUTE = "user_info"

private const val ADD_ADDRESS_ROUTE = "user_info/add/address"
private const val ADD_USER_INFO_ROUTE = "user_info/add"
