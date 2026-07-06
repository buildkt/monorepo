package com.buildkt.feature.userinfo.presentation

sealed interface UserInfoIntent {
    object BackClicked : UserInfoIntent
    data class FirstNameChanged(val value: String) : UserInfoIntent
    data class FirstNameValidationError(val error: String?) : UserInfoIntent
    data class LastNameChanged(val value: String) : UserInfoIntent
    data class LastNameValidationError(val error: String?) : UserInfoIntent
    object SaveUserInfo : UserInfoIntent
    object UserInfoSaved : UserInfoIntent
}
