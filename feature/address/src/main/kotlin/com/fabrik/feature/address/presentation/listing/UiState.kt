package com.fabrik.feature.address.presentation.listing

import androidx.compose.runtime.Immutable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

@Immutable
data class AddressListUiState(
    val isLoading: Boolean = true,
    val addresses: Flow<List<AddressItem>> = emptyFlow()
) {
    @Immutable
    data class AddressItem(
        val id: String,
        val street: String,
        val city: String,
        val isSelected: Boolean
    )
}
