package com.fabrik.flow.account.presentation

import com.fabrik.flow.account.AddressesRoute
import com.fabrik.flow.account.EditProfileRoute
import com.fabrik.mvi.NavigationSideEffect

val NavigationToAddressSideEffect = NavigationSideEffect<AccountUiState, AccountIntent>(route = AddressesRoute)

val NavigationToEditProfileSideEffect = NavigationSideEffect<AccountUiState, AccountIntent>(route = EditProfileRoute)
