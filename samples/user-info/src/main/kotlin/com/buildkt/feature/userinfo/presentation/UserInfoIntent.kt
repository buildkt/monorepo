package com.buildkt.feature.userinfo.presentation

import com.buildkt.mvi.TriggersSideEffect

sealed interface UserInfoIntent {
    @TriggersSideEffect
    object BackClicked : UserInfoIntent

    @TriggersSideEffect
    data class FirstNameChanged(val value: String) : UserInfoIntent

    @TriggersSideEffect
    data class FirstNameValidationError(val error: String?) : UserInfoIntent

    @TriggersSideEffect
    data class LastNameChanged(val value: String) : UserInfoIntent

    @TriggersSideEffect
    data class LastNameValidationError(val error: String?) : UserInfoIntent

    @TriggersSideEffect
    object SaveUserInfo : UserInfoIntent

    @TriggersSideEffect
    object UserInfoSaved : UserInfoIntent
}
