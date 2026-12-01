package com.buildkt.pricetrack.feature.accountmenu

sealed interface AccountMenuIntent {
    data object LogoutClicked : AccountMenuIntent
    data object ViewProfileClicked : AccountMenuIntent
    data object LoadBiometricSettings : AccountMenuIntent
    data class SetBiometricEnabled(val enabled: Boolean) : AccountMenuIntent
    data class BiometricEnabledChanged(val enabled: Boolean) : AccountMenuIntent
}
