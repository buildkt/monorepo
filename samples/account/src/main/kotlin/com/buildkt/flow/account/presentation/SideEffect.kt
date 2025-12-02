package com.buildkt.flow.account.presentation

import com.buildkt.mvi.NavigationSideEffect

val NavigationToAddressSideEffect = NavigationSideEffect<ProfileUiState, ProfileIntent> { _,_ -> AddressesRoute }

val NavigationToEditProfileSideEffect = NavigationSideEffect<ProfileUiState, ProfileIntent> { _,_ -> EditProfileRoute }
