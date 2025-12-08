package com.buildkt.feature.signup

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.navigation
import com.buildkt.mvi.android.LogMiddleware


fun NavGraphBuilder.authenticationFlowNavigation(
    navController: NavController,
    route: String,
) {
    navigation(
        route = route,
        startDestination = AUTH_SIGN_IN_ROUTE,
    ) {
        signupPane(navController, route = AUTH_SIGN_IN_ROUTE) {
            middlewares += LogMiddleware()

            reducer = signupReducer

            sideEffects {
                usernameChanged = ValidateUsername
                emailChanged = ValidateEmail
                passwordChanged = ValidatePassword
            }
        }
    }
}

const val AUTH_FLOW_ROUTE = "auth"

private const val AUTH_SIGN_IN_ROUTE = "sign_in"