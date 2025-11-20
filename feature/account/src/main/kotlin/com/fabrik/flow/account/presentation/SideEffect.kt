package com.fabrik.flow.account.presentation

import com.fabrik.mvi.NavigationSideEffect

val NavigationToAddressSideEffect = NavigationSideEffect<ProfileUiState, ProfileIntent> { _,_ -> AddressesRoute }

val NavigationToEditProfileSideEffect = NavigationSideEffect<ProfileUiState, ProfileIntent> { _,_ -> EditProfileRoute }
