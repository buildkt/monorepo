package com.buildkt.feature.userinfo.presentation

import com.buildkt.mvi.Reducer

fun userInfoReducer() = Reducer<UserInfoUiState, UserInfoIntent> { state, intent ->

    when (intent) {
        is UserInfoIntent.BackClicked -> state
        is UserInfoIntent.FirstNameChanged -> state.copy(
            firstName = intent.value,
            firstNameError = null
        )
        is UserInfoIntent.FirstNameValidationError -> state.copy(
            firstNameError = intent.error
        )
        is UserInfoIntent.LastNameChanged -> state.copy(
            lastName = intent.value,
            lastNameError = null
        )
        is UserInfoIntent.LastNameValidationError -> state.copy(
            lastNameError = intent.error
        )
        is UserInfoIntent.SaveUserInfo -> state.copy(
            isLoading = true,
        )
        is UserInfoIntent.UserInfoSaved -> state.copy(
            isLoading = true,
        )
    }
}
