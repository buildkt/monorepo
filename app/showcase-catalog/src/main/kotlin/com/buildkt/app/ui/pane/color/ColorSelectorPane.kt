//package com.buildkt.app.ui.pane.color
//
//import androidx.compose.foundation.background
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.Row
//import androidx.compose.foundation.layout.WindowInsets
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.layout.size
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.automirrored.filled.ArrowBack
//import androidx.compose.material3.Button
//import androidx.compose.material3.ExperimentalMaterial3Api
//import androidx.compose.material3.Icon
//import androidx.compose.material3.IconButton
//import androidx.compose.material3.MaterialTheme
//import androidx.compose.material3.Text
//import androidx.compose.material3.TextField
//import androidx.compose.material3.TextFieldDefaults
//import androidx.compose.material3.TopAppBar
//import androidx.compose.material3.TopAppBarDefaults
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.LaunchedEffect
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.res.stringResource
//import androidx.compose.ui.text.TextRange
//import androidx.compose.ui.text.input.TextFieldValue
//import androidx.compose.ui.tooling.preview.Preview
//import androidx.compose.ui.unit.Dp
//import com.buildkt.app.R
//import com.buildkt.material3.components.DecoratedTextField
//import com.buildkt.material3.components.TextFieldError
//import com.buildkt.material3.components.TextFieldHelperText
//import com.buildkt.material3.tokens.Spacers
//import com.buildkt.material3.ExtendedMaterialTheme
//import com.buildkt.material3.tokens.spacers
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun ColorInputPane(
//    state: ColorSelectorUIState,
//    onColorUpdated: (TextFieldValue) -> Unit,
//    onBack: () -> Unit,
//    onSave: (color: Color) -> Unit,
//    onSaved: () -> Unit,
//    modifier: Modifier = Modifier,
//) {
//    LaunchedEffect(state.isSaved) {
//        if (state.isSaved) { onSaved() }
//    }
//
//    Column(modifier = modifier) {
//        TopAppBar(
//            colors = TopAppBarDefaults.topAppBarColors(
//                containerColor = Color.Transparent,
//            ),
//            navigationIcon = {
//                IconButton(onClick = onBack) {
//                    Icon(
//                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
//                        contentDescription = null,
//                    )
//                }
//            },
//            title = {
//                Text(
//                    text = stringResource(R.string.colors_selection),
//                    style = MaterialTheme.typography.titleMedium,
//                )
//            },
//            windowInsets = WindowInsets(MaterialTheme.spacers.none),
//        )
//
//        Row(
//            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
//            verticalAlignment = Alignment.Top,
//            modifier = Modifier
//                .padding(horizontal = MaterialTheme.spacers.medium)
//                .fillMaxWidth()
//        ) {
//            Box(
//                modifier = Modifier
//                    .background(color = state.color, shape = MaterialTheme.shapes.large)
//                    .size(size = MaterialTheme.spacers.selectedColorBoxSize)
//            )
//
//            DecoratedTextField(
//                textField = {
//                    TextField(
//                        value = state.draftColor,
//                        label = { Text(text = stringResource(R.string.color_hex)) },
//                        prefix = { Text(text = stringResource(R.string.symbol_hash)) },
//                        onValueChange = { value ->
//                            // Filter valid hex chars
//                            val filteredText = value.text.filter { it.isDigit() || it in 'a'..'f' || it in 'A'..'F' }
//                            val limited = filteredText.take(8) // for AARRGGBB
//
//                            // Adjust cursor position (stay within bounds)
//                            val selectionStart = limited.length.coerceAtMost(value.selection.start)
//                            val selectionEnd = limited.length.coerceAtMost(value.selection.end)
//
//                            onColorUpdated(
//                                TextFieldValue(
//                                    text = limited,
//                                    selection = TextRange(selectionStart, selectionEnd),
//                                    composition = null // reset IME composition
//                                )
//                            )
//                        },
//                        isError = state.error != null,
//                        modifier = Modifier.fillMaxWidth()
//                    )
//                },
//                isError = state.error != null,
//                error = {
//                    TextFieldError(text = when (state.error) {
//                        ColorError.InvalidHexLength -> stringResource(R.string.invalid_length)
//                        ColorError.MalformedColor -> stringResource(R.string.malformed_hex_color)
//                        null -> ""
//                    })
//                },
//                helperText = {
//                    TextFieldHelperText(text = stringResource(R.string.expected_in_argb_format))
//                }
//            )
//        }
//
//        Button(
//            enabled = state.error == null,
//            onClick = { onSave(state.color) },
//            modifier = Modifier
//                .align(alignment = Alignment.End)
//                .padding(horizontal = MaterialTheme.spacers.medium)
//                .padding(top = MaterialTheme.spacers.medium)
//                .padding(bottom = MaterialTheme.spacers.small)
//        ) {
//            Text(text = stringResource(R.string.save))
//        }
//    }
//}
//
//@Preview
//@Composable
//fun ColorInputPanePreview() {
//    ExtendedMaterialTheme {
//        Column {
//            ColorInputPane(
//                state = ColorSelectorUIState(
//                    appId = "test",
//                    colorId = "primary",
//                    color = MaterialTheme.colorScheme.tertiary
//                ),
//                onColorUpdated = { },
//                onBack = { },
//                onSave = { },
//                onSaved = { },
//            )
//            ColorInputPane(
//                state = ColorSelectorUIState(
//                    appId = "test",
//                    colorId = "tertiary",
//                    color = MaterialTheme.colorScheme.tertiary,
//                    error = ColorError.MalformedColor
//                ),
//                onColorUpdated = { },
//                onBack = { },
//                onSave = { },
//                onSaved = { },
//            )
//        }
//    }
//}
//
//private val Spacers.selectedColorBoxSize: Dp
//    get() = TextFieldDefaults.MinHeight
