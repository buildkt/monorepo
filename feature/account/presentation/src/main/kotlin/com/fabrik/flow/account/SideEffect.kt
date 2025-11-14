package com.fabrik.flow.account

import com.fabrik.mvi.NavigationSideEffect

val NavigationToAddressSideEffect = NavigationSideEffect<ProfileUiState, ProfileIntent>(route = AddressesRoute)

val NavigationToEditProfileSideEffect = NavigationSideEffect<ProfileUiState, ProfileIntent>(route = EditProfileRoute)
