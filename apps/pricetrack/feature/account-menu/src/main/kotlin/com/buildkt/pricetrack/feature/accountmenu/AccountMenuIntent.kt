package com.buildkt.pricetrack.feature.accountmenu

import com.buildkt.pricetrack.domain.Session

sealed interface AccountMenuIntent {
    data object LoadAccountInfo : AccountMenuIntent
    data object LoginClicked : AccountMenuIntent
    data object LogoutClicked : AccountMenuIntent
    data object ViewProfileClicked : AccountMenuIntent
    data class SessionChanged(val session: Session?) : AccountMenuIntent
    data object LoadBiometricSettings : AccountMenuIntent
    data class SetBiometricEnabled(val enabled: Boolean) : AccountMenuIntent
    data class BiometricEnabledChanged(val enabled: Boolean) : AccountMenuIntent
}
