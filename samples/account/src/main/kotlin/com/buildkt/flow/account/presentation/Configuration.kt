package com.buildkt.flow.account.presentation

import com.buildkt.feature.address.presentation.create.AddressConfiguration
import com.buildkt.feature.billinginfo.presentation.BuyerInfoConfiguration
import com.buildkt.mvi.SideEffect

@GenerateConfigurationDsl
data class AccountConfiguration(
    val route: String,
    val profileScreen: ProfileConfiguration,
    val editProfileScreen: BuyerInfoConfiguration,
    val addressScreen: AddressConfiguration,
)

@GenerateConfigurationDsl
data class ProfileConfiguration(
    val route: String,
    val sideEffects: ProfileSideEffects,
)

data class ProfileSideEffects(
    val navigateToAddress: SideEffect<ProfileUiState, ProfileIntent> = NavigationToAddressSideEffect,
    val navigateToEditProfile: SideEffect<ProfileUiState, ProfileIntent> = NavigationToEditProfileSideEffect,
)