package com.buildkt.feature.userinfo.presentation

data class UserInfoUiState(
    val firstName: String = "",
    val lastName: String = "",
    val firstNameError: String? = null,
    val lastNameError: String? = null,
    val isLoading: Boolean = false,
) {
    val isSaveEnabled: Boolean =
        !firstName.isBlank() &&
            firstNameError.isNullOrBlank() &&
            !lastName.isBlank() &&
            lastNameError.isNullOrBlank() &&
            !isLoading
}
