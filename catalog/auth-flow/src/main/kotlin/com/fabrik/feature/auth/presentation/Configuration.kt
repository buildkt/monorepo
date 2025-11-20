package com.fabrik.feature.auth.presentation

import com.fabrik.feature.signup.signupConfiguration

fun defaultSignUpConfiguration() = signupConfiguration(route = SignUpRoute) {

}

const val SignUpRoute = "sign_up"