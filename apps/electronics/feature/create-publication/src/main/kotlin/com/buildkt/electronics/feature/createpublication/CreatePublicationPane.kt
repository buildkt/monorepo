package com.buildkt.electronics.feature.createpublication

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.buildkt.electronics.domain.ProductCategory
import com.buildkt.material3.components.BottomNavigationBar
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.NavigationBarItem
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.android.CollectUiEvents
import com.buildkt.mvi.android.UiEvent
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@MviScreen(
    uiState = CreatePublicationUiState::class,
    intent = CreatePublicationIntent::class,
)
fun CreatePublicationPane(
    state: CreatePublicationUiState,
    onIntent: (CreatePublicationIntent) -> Unit,
    uiEvents: Flow<UiEvent>,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) { onIntent(CreatePublicationIntent.PaneLaunched) }

    val snackbarHostState = remember { SnackbarHostState() }
    CollectUiEvents(uiEvents, snackbarHostState)

    ScreenScaffold(
        modifier = modifier,
        title = "Sell an Item",
        onBackClicked = null,
        isLoading = state.isLoading,
        snackbarHostState = snackbarHostState,
        bottomBar = {
            BottomNavigationBar(
                navigationBarItem1 = {
                    NavigationBarItem(
                        onClick = { onIntent(CreatePublicationIntent.ListingTabClicked) },
                        label = "Browse",
                        icon = Icons.Outlined.Home,
                        selected = false,
                    )
                },
                navigationBarItem2 = {
                    NavigationBarItem(
                        onClick = { },
                        label = "Sell",
                        icon = Icons.Outlined.AddBox,
                        selected = true,
                    )
                },
                navigationBarItem3 = {
                    NavigationBarItem(
                        onClick = { onIntent(CreatePublicationIntent.ProfileTabClicked) },
                        label = "Profile",
                        icon = Icons.Outlined.AccountCircle,
                        selected = false,
                    )
                },
            )
        },
        content = {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(MaterialTheme.spacers.medium),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.medium),
            ) {
                OutlinedTextField(
                    value = state.name,
                    onValueChange = { onIntent(CreatePublicationIntent.NameChanged(it)) },
                    label = { Text("Product Name") },
                    placeholder = { Text("e.g., Samsung 55\" Smart TV") },
                    isError = state.nameError != null,
                    supportingText = state.nameError?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = state.description,
                    onValueChange = { onIntent(CreatePublicationIntent.DescriptionChanged(it)) },
                    label = { Text("Description") },
                    placeholder = { Text("Describe your item in detail...") },
                    isError = state.descriptionError != null,
                    supportingText = state.descriptionError?.let { { Text(it) } },
                    minLines = 4,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = state.price,
                    onValueChange = { onIntent(CreatePublicationIntent.PriceChanged(it)) },
                    label = { Text("Price") },
                    placeholder = { Text("0.00") },
                    prefix = { Text("$") },
                    isError = state.priceError != null,
                    supportingText = state.priceError?.let { { Text(it) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )

                var categoryExpanded by remember { mutableStateOf(false) }

                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = it },
                ) {
                    OutlinedTextField(
                        value = state.selectedCategory?.displayName ?: "",
                        onValueChange = { },
                        readOnly = true,
                        label = { Text("Category") },
                        placeholder = { Text("Select a category") },
                        isError = state.categoryError != null,
                        supportingText = state.categoryError?.let { { Text(it) } },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                    )

                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false },
                    ) {
                        ProductCategory.entries.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.displayName) },
                                onClick = {
                                    onIntent(CreatePublicationIntent.CategorySelected(category))
                                    categoryExpanded = false
                                },
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = state.imageUrl,
                    onValueChange = { onIntent(CreatePublicationIntent.ImageUrlChanged(it)) },
                    label = { Text("Image URL (optional)") },
                    placeholder = { Text("https://...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(MaterialTheme.spacers.medium))

                Button(
                    onClick = { onIntent(CreatePublicationIntent.PublishClicked) },
                    enabled = state.isFormValid && !state.isLoading,
                    modifier = Modifier.fillMaxWidth(),
                    text = "Publish Item",
                )
            }
        },
    )
}
