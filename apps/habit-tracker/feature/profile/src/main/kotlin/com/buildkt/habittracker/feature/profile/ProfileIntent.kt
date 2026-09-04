package com.buildkt.habittracker.feature.profile

sealed interface ProfileIntent {
    data object Logout : ProfileIntent
}
