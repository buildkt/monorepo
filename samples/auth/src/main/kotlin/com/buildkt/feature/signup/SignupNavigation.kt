package com.buildkt.feature.signup

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.navigation

fun NavGraphBuilder.authenticationFlowNavigation(
    navController: NavController,
    route: String,
) {
    navigation(
        route = route,
        startDestination = AuthRoutes.SignIn.route,
    ) {
        signupPane(navController, route = AuthRoutes.SignIn.route) {
            reducer = SignupReducer

            sideEffects {
                usernameChanged = ValidateUsername
                emailChanged = ValidateEmail
                passwordChanged = ValidatePassword
            }
        }
    }
}

sealed interface AuthRoutes {
    val route: String

    companion object : AuthRoutes {
        override val route = "auth"
    }

    data object SignIn : AuthRoutes {
        override val route = "auth/sign_in"
    }
}
