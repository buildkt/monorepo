package com.buildkt.feature.userinfo.presentation

import com.buildkt.feature.userinfo.domain.UserInfo
import com.buildkt.feature.userinfo.domain.UserInfoRepository
import com.buildkt.mvi.sideEffect

val validateLasName = sideEffect<UserInfoUiState, UserInfoIntent> { state, _ ->
    val lastName = state.lastName

    if (lastName.length <= 2) {
        UserInfoIntent.LastNameValidationError(error = "Invalid last name")
    } else {
        null
    }
}

val validateName = sideEffect<UserInfoUiState, UserInfoIntent> { state, _ ->
    val firstName = state.firstName

    if (firstName.length <= 2) {
        UserInfoIntent.FirstNameValidationError(error = "Invalid name")
    } else {
        null
    }
}

fun performSaveUserInfo(userInfoRepository: UserInfoRepository) = sideEffect<UserInfoUiState, UserInfoIntent> {
        state,
        intent
    ->
    userInfoRepository.upsertUser(
        buyer = UserInfo(
            name = state.firstName,
            lastName = state.lastName,
        )
    )

    UserInfoIntent.UserInfoSaved
}
