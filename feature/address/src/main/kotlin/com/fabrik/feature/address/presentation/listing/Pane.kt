package com.fabrik.feature.address.presentation.listing

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fabrik.feature.address.domain.Address
import com.fabrik.material3.ExtendedMaterialTheme
import com.fabrik.material3.components.Button
import com.fabrik.material3.components.ListItem
import com.fabrik.material3.components.ScreenScaffold
import com.fabrik.material3.components.Text
import com.fabrik.material3.components.TextStyle
import com.fabrik.material3.tokens.spacers
import com.fabrik.mvi.NavigablePane
import com.fabrik.mvi.android.CollectUiEvents
import com.fabrik.mvi.android.UiEvent
import com.valentinilk.shimmer.shimmer
import kotlinx.coroutines.flow.SharedFlow

@NavigablePane(reducer = AddressListReducer::class)
@Composable
fun AddressListPane(
    state: AddressListUiState,
    onIntent: (AddressListIntent) -> Unit,
    uiEvents: SharedFlow<UiEvent>,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) { onIntent(AddressListIntent.PaneLaunched) }
    val snackbarHostState = remember { SnackbarHostState() }
    CollectUiEvents(uiEvents, snackbarHostState)

    ScreenScaffold(
        title = "Addresses",
        onBackClicked = { onIntent(AddressListIntent.BackClicked) },
        snackbarHostState = snackbarHostState,
        modifier = modifier,
        floatingActionButton = {
            Button(
                text = "New address",
                onClick = { onIntent(AddressListIntent.AddNewAddressSelected) },
                leadingIcon = Icons.Default.Add,
            )
        }
    ) { paddingValues ->
        val addresses by state.addresses.collectAsState(initial = emptyList())

        when {
            state.isLoading -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    userScrollEnabled = false
                ) {
                    item {
                        Box(
                            modifier = Modifier
                                .padding(
                                    horizontal = MaterialTheme.spacers.medium,
                                    vertical = MaterialTheme.spacers.medium
                                )
                                .fillMaxWidth(fraction = 0.4f)
                                .height(height = 24.dp)
                                .placeholder()
                        )
                    }
                    items(count = 4) {
                        AddressItemRowPlaceholder()
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.padding(start = 56.dp, end = 16.dp)
                        )
                    }
                }
            }
            addresses.isEmpty() -> {
                EmptyState(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(all = MaterialTheme.spacers.large)
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    item {
                        Text(
                            text = "Saved addresses",
                            style = TextStyle.Title,
                            modifier = Modifier.padding(all = MaterialTheme.spacers.medium)
                        )
                    }
                    items(items = addresses, key = { it.address.id }) { address ->
                        AddressItemRow(
                            address = address,
                            onAddressClicked = { onIntent(AddressListIntent.AddressSelected(addressId = address.address.id)) },
                            onEditClicked = { onIntent(AddressListIntent.EditAddressSelected(addressId = address.address.id)) }
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.padding(start = 56.dp, end = 16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AddressItemRow(
    address: AddressListUiState.AddressItem,
    onAddressClicked: () -> Unit,
    onEditClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    ListItem(
        modifier = modifier,
        onClick = onAddressClicked,
        leadingContent = {
            val tint = if (address.isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = "Address",
                modifier = Modifier.size(size = 24.dp),
                tint = tint
            )
        },
        trailingContent = {
            IconButton(onClick = onEditClicked) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit address",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        content = {
            val primaryColor = if (address.isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            val secondaryColor = if (address.isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            Text(
                text = address.address.street,
                style = TextStyle.Body,
                color = primaryColor
            )
            Text(
                text = address.address.city,
                style = TextStyle.BodySubtle,
                color = secondaryColor,
            )
        }
    )
}

@Composable
private fun AddressItemRowPlaceholder(modifier: Modifier = Modifier) {
    ListItem(
        modifier = modifier,
        leadingContent = {
            Box(
                modifier = Modifier
                    .size(size = 24.dp)
                    .placeholder(shape = MaterialTheme.shapes.extraLarge)
            )
        },
        trailingContent = {
            Box(
                modifier = Modifier
                    .size(size = 24.dp)
                    .placeholder(shape = MaterialTheme.shapes.extraLarge)
            )
        },
        content = {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = 0.7f)
                    .height(height = 20.dp)
                    .placeholder()
            )
            Spacer(Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = 0.4f)
                    .height(height = 16.dp)
                    .placeholder()
            )
        }
    )
}

@Composable
private fun EmptyState(
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Outlined.Inbox,
    title: String = "No addresses yet",
    subtitle: String = "When you add a new address, it will appear here."
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(MaterialTheme.spacers.medium))
        Text(
            text = title,
            style = TextStyle.Title,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(MaterialTheme.spacers.small))
        Text(
            text = subtitle,
            style = TextStyle.BodySubtle,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(0.8f)
        )
    }
}

@Composable
private fun Modifier.placeholder(
    enabled: Boolean = true,
    color: Color = MaterialTheme.colorScheme.surfaceVariant, //.copy(alpha = 0.5f),
    shape: Shape = MaterialTheme.shapes.small
): Modifier = if (enabled) {
    this
        .shimmer()
        .background(color = color, shape = shape)
} else {
    this
}

@Preview(name = "Loaded State")
@Composable
private fun AddressListPanePreview() = ExtendedMaterialTheme {
//    AddressListPane(
//        state = AddressListUiState(
//            isLoading = false,
//            addresses = flowOf(
//                listOf(
//                    AddressListUiState.AddressItem(
//                        address = Address(1, "Main Street 123", "Berlin, 10115", "", ""),
//                        isSelected = true
//                    ),
//                    AddressListUiState.AddressItem(
//                        address = Address(2, "Alexanderplatz 1", "Berlin, 10178", "", ""),
//                        isSelected = false
//                    ),
//                    AddressListUiState.AddressItem(
//                        address = Address(3, "Side Alley 45", "Hamburg, 20457", "", ""),
//                        isSelected = false
//                    )
//                )
//            )
//        ),
//        onIntent = {}
//    )
}

@Preview(name = "Loading State")
@Composable
private fun AddressListPaneLoadingPreview() = ExtendedMaterialTheme {
//    AddressListPane(
//        state = AddressListUiState(isLoading = true),
//        onIntent = {}
//    )
}

@Preview(name = "Empty State")
@Composable
private fun AddressListPaneEmptyPreview() = ExtendedMaterialTheme {
//    AddressListPane(
//        state = AddressListUiState(
//            isLoading = false,
//            addresses = flowOf(emptyList())
//        ),
//        onIntent = {}
//    )
}
